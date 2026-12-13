# OnAndOn

A phone-first fitness tracker: gym sessions by muscle-group split, food logging with a full
nutrient breakdown, and an end-of-day verdict built from your Apple Watch burn.

- **Front end:** React + TypeScript + Vite, installable as a PWA (Add to Home Screen)
- **Back end:** Java 21, Spring Boot 3, JPA (H2 locally, Neon Postgres when hosted)
- **Tests:** JUnit/MockMvc + Vitest/Testing Library, plus sample-day scenarios that run end to end

## Features

**Gym**
- Splits: Chest + Biceps, Back + Triceps, Shoulders, Legs
- Tick the equipment your gym has (dumbbells, barbell, cables, machines, Smith, bodyweight) and get one
  exercise per region (upper/mid/lower chest, biceps long/short head, lats, side delts, quads...)
- One exercise at a time: form cues, **where you should feel it**, a Swap button for alternatives,
  then **Next**
- Log sets with reps and weight (kg/lb toggle)

**Food**
- Type ingredients with grams (`200g chicken breast`, `White rice - 250 g`, `2 eggs`, `4 oz salmon`)
- Editable per-item breakdown: calories, protein, carbs, fat, fiber, added sugar. Changing grams rescales the item
- Calories are always one number. Foods that vary (pizza, curry, burgers...) and typed ranges
  (`protein bar: 200-250 kcal`, or `300-400` typed into a box) use the **higher** number
- Foods it doesn't know are flagged in red for you to fill in
- Photo button: take a picture of the plate and a vision model estimates each item (grams, calories, macros)
  into the same editable breakdown. Anything you typed first (a restaurant, a brand) goes along as a hint.
  Needs `ANTHROPIC_API_KEY`; without it you type the ingredients yourself

**Today**
- Enter Apple Watch **Total** and **Active** calories by hand
- Summary: calories eaten, protein, fiber, total burned, adjusted burn, active calories,
  deficit or surplus, and a **Good day / Bad day** verdict with reasons. It never lists foods
- Adjusted burn = total − 25% of active (watches tend to over-count active calories; configurable)

## Personal stats (kept out of git)

```bash
cp backend/personal-stats.example.json backend/personal-stats.local.json
# edit weight, goal (CUT / MAINTAIN / BULK), protein g/kg, fiber target, deficit range
```

`*.local.json` is gitignored. Without the file the app uses neutral defaults from the example.

| Field | Meaning |
|---|---|
| `goal` | `CUT`, `MAINTAIN` or `BULK` |
| `proteinPerKg` | protein target = weight × this. A day needs ≥ 90% of it to be good |
| `rangeMin` / `rangeMax` | CUT: acceptable deficit range. BULK: surplus range. MAINTAIN: `rangeMax` is the allowed swing |
| `activeBurnDiscount` | share of watch active calories to ignore in adjusted burn |

## Run locally

```bash
# API with five sample days preloaded (in-memory DB)
cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Front end with hot reload (proxies /api to :8080)
cd frontend && npm install && npm run dev -- --host
```

Open the printed network URL on your phone (same Wi-Fi) and use **Share → Add to Home Screen**.
Without the `dev` profile, data is saved to `backend/data/` (gitignored).

## Tests

```bash
cd backend && mvn test       # unit tests, API tests, dev scenarios
cd frontend && npm test      # component and helper tests
```

### Dev test scenarios

`backend/src/main/resources/seed/*.json` holds sample days (meals as ingredient text, watch burn,
workout sets and the **expected verdict**). The same files:

1. seed the database when running with the `dev` profile (dated relative to today), and
2. run end to end through the HTTP API in `DevScenarioTest`, which also checks that the summary
   never contains a food name.

| Scenario | Expected |
|---|---|
| Chest + biceps, high protein, ~480 kcal deficit | GOOD |
| Legs day, pizza night (surplus) | BAD |
| Shoulders, deficit but protein too low | BAD |
| Back + triceps on ~770 kcal (crash deficit) | BAD |
| Today in progress, no watch burn yet | PENDING |

Test-only edge cases live in `backend/src/test/resources/scenarios/`. To add a scenario, drop in another JSON file.
The full list of tests and a manual phone check are in [docs/TEST_SCENARIOS.md](docs/TEST_SCENARIOS.md).

## Deploying

```
pull request ──► CI: backend tests, frontend tests, Docker build
merge to main ─► CI again ─► React app to GitHub Pages
                          └► Render deploy hook ─► Spring Boot API on Render ─► Neon Postgres
```

Every pull request runs the checks in `.github/workflows/ci.yml`. When a pull request is merged into
`main`, the same checks run, and only if they pass the workflow deploys both halves. A deploy whose
setting is missing is skipped with a notice, so the checks stay green before setup is finished.

All three services have free plans. Render's free plan sleeps after 15 minutes without traffic, so the
first request after a break takes about a minute.

### One-time setup (in this order)

**1. Neon (database)**
1. Sign up at [neon.tech](https://neon.tech) (GitHub sign-in works) and create a project, e.g. `onandon`.
2. On the project dashboard press **Connect** and copy the connection string. It looks like
   `postgresql://user:password@ep-xxxx.us-east-2.aws.neon.tech/neondb?sslmode=require`.
   Keep it private: it contains the database password.

**2. Render (API)**
1. Sign up at [render.com](https://render.com) with GitHub and allow access to the `onandon` repo.
2. **New → Blueprint**, pick the repo. Render reads `render.yaml` and creates the free `onandon` service.
3. When it asks for values, paste the Neon string into `DATABASE_URL`, and your Anthropic API key into
   `ANTHROPIC_API_KEY` and a model ID into `PHOTO_ESTIMATE_MODEL` (leave either empty to keep photos off).
4. Open the service → **Environment** and copy the generated `ONANDON_ACCESS_TOKEN`. That is the
   passcode the phone app asks for once.
5. Optional: **Environment → Secret Files**, add `personal-stats.local.json` with your body stats.
6. **Settings → Deploy Hook**: copy the URL. Note the service address, e.g. `https://onandon.onrender.com`.

**3. GitHub (repo settings)**
1. **Settings → Secrets and variables → Actions → Secrets**: new secret `RENDER_DEPLOY_HOOK_URL` = the deploy hook URL.
2. Same page, **Variables** tab: new variable `API_URL` = the Render address, with no trailing slash.
3. **Settings → Pages → Build and deployment → Source: GitHub Actions**.
4. Optional: **Settings → Branches → Add rule** for `main`, tick *Require status checks to pass* and pick
   `backend`, `frontend` and `docker`, so nothing merges with failing tests.
5. **Actions → CI/CD → Run workflow** on `main` (or merge any pull request) to deploy for the first time.

The app is then at `https://adithdav.github.io/onandon/`. If your Render address or Pages address differ,
change `API_URL` and the `ALLOWED_ORIGINS` value on Render to match.

**Anthropic API key:** sign in at [console.anthropic.com](https://console.anthropic.com) (a Console account
is separate from your chat subscription), add credit under **Billing**, then create a key under **API Keys**. Each
photo is one request, roughly a few cents. Pick the model ID for `PHOTO_ESTIMATE_MODEL` from the models page in
the Console; a smaller model costs less.

### Environment variables

| Variable | Where | Purpose |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Render | `postgres` uses `DATABASE_URL` instead of the local H2 file |
| `DATABASE_URL` | Render (secret) | Neon connection string (`postgresql://…` or `jdbc:postgresql://…`) |
| `DATABASE_USERNAME` / `DATABASE_PASSWORD` | Render (secret) | Only if the URL has no user and password in it |
| `ONANDON_ACCESS_TOKEN` | Render (generated) | Passcode the app asks for; blank turns the check off (local only) |
| `ALLOWED_ORIGINS` | Render | Comma-separated sites allowed to call the API, e.g. `https://adithdav.github.io` |
| `ANTHROPIC_API_KEY` | Render (secret) | Turns on photo estimates; blank keeps them off |
| `PHOTO_ESTIMATE_MODEL` | Render | Model ID for photos, from the Anthropic models page; photos stay off until both this and the key are set |
| `PERSONAL_STATS_FILE` | Render | Path of the body-stats secret file |
| `RENDER_DEPLOY_HOOK_URL` | GitHub secret | Lets Actions start a Render deploy after the tests pass |
| `API_URL` | GitHub variable | Render address baked into the Pages build as `VITE_API_BASE` |

Never commit any of these values. `.env` and `*.local.json` are gitignored.

### Run it all in Docker instead

One Docker image serves both halves (the React build is served by Spring Boot):

```bash
docker build -t onandon . && docker run -p 8080:8080 -e ONANDON_ACCESS_TOKEN=pick-a-passcode onandon
```

## Photo calorie estimates

With `ANTHROPIC_API_KEY` set, `VisionPhotoAnalyzer` sends the photo (shrunk on the phone to about
1568 px) and your typed notes to the vision model, and gets back structured items. The rules it follows:

- one calorie number per item, and the **higher** estimate when unsure (rounded up);
- what you typed beats what the photo seems to show; restaurant portions are assumed for restaurant food;
- assumptions come back as a note under the breakdown, which you can edit before saving.

Tests never call the API: `VisionGateway` is a one-method interface that the tests replace with a fake.
Without a key, `DisabledPhotoAnalyzer` answers "not configured" and you type the ingredients.
