# OnAndOn: gym and calorie tracker

A mobile-first web app for logging gym sessions and food, with a daily summary that shows calories eaten, protein, fiber, Apple Watch burn (adjusted), deficit or surplus, and a good-or-bad-day verdict.

- **Backend:** Java 21, Spring Boot 4.2, JPA (H2 file database by default, Postgres via `DATABASE_URL`).
- **Frontend:** React + TypeScript + Vite in `frontend/`, installable on a phone as a PWA.
- **Shared:** `shared/exercises.json` (exercise library) and `shared/sample-data.json` (a sample week).

## Run the backend

```bash
cd backend
mvn test                              # 68 tests
LOAD_SAMPLE_DATA=true mvn spring-boot:run   # http://localhost:8080
```

## Run the app on your phone (local network)

```bash
cd backend && LOAD_SAMPLE_DATA=true mvn spring-boot:run   # API on :8080
cd frontend && npm install && npm run dev -- --host       # proxies /api to :8080
```

Open the printed network address on your phone and use Share, Add to Home Screen.

```bash
cd frontend && npm test        # Vitest: ingredient parser, editor, workout flow, summary
```

### What the app does

- **Today:** end-of-day card with calories eaten, protein, fiber, total burned, adjusted burn, active calories,
  deficit or surplus and a good or bad verdict (never a list of foods). Apple Watch total, active and steps are typed in.
- **Gym:** pick a split (the rotation's next day is suggested), tick the equipment you have, then go one exercise at a
  time: region, form cues, where to feel it, what to fix if you feel it elsewhere, the overload hint and last time's
  sets. Swap gives another exercise for the same area. Log reps and weight in your unit, then Next.
- **Food:** type ingredients with grams (`200g chicken breast`, `2 eggs`, `4 oz salmon`) and the phone breaks them
  down from a built-in table: calories, protein, carbs, fat, fiber and added sugar per item, all editable. Changing
  grams rescales the item. Foods that vary (pizza, curry, burgers) and typed ranges (`200-250 kcal`) use the higher
  number. Unknown foods are flagged for you to fill in. The photo button sends the picture to `/api/food/estimate`,
  which works once a vision provider is configured on the server.
- **Settings:** access token for the server, daily targets, lb or kg.

## Environment variables

| Variable | What it does |
|---|---|
| `SPRING_PROFILES_ACTIVE=postgres` | Use the hosted Postgres database instead of the local H2 file |
| `DATABASE_URL` | With the postgres profile: Neon's connection string, as Neon shows it (`postgresql://user:password@host/db?sslmode=require`) |
| `APP_ACCESS_TOKEN` | When set, every `/api/**` call must send `X-App-Token` with this value |
| `ALLOWED_ORIGINS` | Comma-separated origins allowed to call the API (default `http://localhost:5173`) |
| `LOAD_SAMPLE_DATA` | `true` loads the sample week into an empty database |
| `PERSONAL_SEED_PATH` | Path to your own `personal-seed.json` (same shape as `shared/sample-data.json`); gitignored, loaded into an empty database |

Your body stats (weight, height, targets) belong only in `personal-seed.json`, which is never committed. The committed sample uses made-up profile numbers.

## API

| Endpoint | Purpose |
|---|---|
| `GET/PUT /api/profile` | Targets, units, equipment, dietary notes |
| `GET/POST /api/food`, `PUT/DELETE /api/food/{id}` | Meals with a per-item breakdown; totals are recalculated from items |
| `POST /api/food/estimate` | Photo or text estimate (returns 503 until a vision provider is configured) |
| `GET /api/activity`, `PUT /api/activity/{date}` | Apple Watch total and active calories, steps, weigh-in |
| `GET /api/summary/{date}`, `GET /api/summary?from&to` | Daily summary and verdict |
| `GET /api/exercises`, `/{id}`, `/{id}/alternatives`, `/{id}/history` | Exercise library, swaps, history |
| `GET /api/workouts/plan` | Today's split day with progressive-overload hints |
| `POST /api/workouts`, `POST /api/workouts/{id}/sets`, `PUT /api/workouts/{id}/finish` | Log a session |

## Rules the app follows

- Adjusted burn = resting (total − active) + active × 0.8 (the factor is in the profile).
- Balance = adjusted burn − eaten; positive is a deficit.
- A good day: at or under the calorie target, protein at least 80% of target, and no surplus.
- Overload: when every set at the top weight reaches the top of the rep range, add 5 lb (upper body) or 10 lb (lower body); otherwise aim for one more rep on the weakest set.
- Split rotation: chest and biceps, back and triceps, legs, shoulders.

## Hosting (free, no card)

- **Front end:** GitHub Pages, built and deployed by `.github/workflows/ci.yml` on every push to `main` once `frontend/` exists.
- **Backend:** Render free web service from `render.yaml` (it sleeps after 15 minutes idle and takes about a minute to wake).
- **Database:** Neon free Postgres.

### One-time setup

1. **Neon:** sign up at neon.tech with GitHub, create a project named `onandon`, then copy the connection string from the project's Connect button.
2. **Render:** sign up at render.com with GitHub and let it see the OnAndOn repo. Choose New, then Blueprint, pick OnAndOn, and Render reads `render.yaml`. When it asks for values, paste the Neon string into `DATABASE_URL` and a long random text into `APP_ACCESS_TOKEN` (for example from `openssl rand -hex 24`). Your API will be at `https://onandon-api.onrender.com` or a similar name Render shows.
3. **GitHub Pages:** in the repo's Settings, open Pages and set Source to GitHub Actions. Then in Settings, Secrets and variables, Actions, Variables, add `VITE_API_URL` with your Render URL.
4. **Phone:** open `https://adithdav.github.io/onandon/`, enter the access token once in Settings, then use Share, Add to Home Screen.

The repo is public, so nothing secret is in it: the database string, access token and any photo API key live only in Render's settings.

## Still to do

- Weight trend screen.
- Photo calorie estimates (choose a vision provider; the key goes in an environment variable, never in git).
- `docs/TEST_SCENARIOS.md`, CI, and hosting.
