# OnAndOn

OnAndOn is a mobile-first fitness tracking web app that combines strength training, nutrition logging and
daily energy balance in one place. It is built as an installable Progressive Web App on a React front end,
backed by a Spring Boot REST API, and developed test-first with end-to-end scenario tests.

- **Front end:** React, TypeScript, Vite, installable as a PWA
- **Back end:** Java 21, Spring Boot 3, Spring Data JPA (H2 locally, PostgreSQL in production)
- **Testing:** JUnit 5 and MockMvc, Vitest and Testing Library, JSON-driven scenario tests
- **Delivery:** GitHub Actions CI, GitHub Pages for the PWA, Render for the API, Neon for PostgreSQL

## Features

### Guided workouts
- Four muscle-group splits: Chest + Biceps, Back + Triceps, Shoulders, Legs
- Exercise suggestions per muscle region (upper, mid and lower chest; biceps long and short head; lats;
  front, side and rear delts; quads, hamstrings, glutes, calves) filtered by the equipment available
- One exercise at a time with form cues, the target muscle to feel, alternatives and a **Next** step
- Set logging with reps and weight in kg or lb

### Nutrition logging
- Free-text ingredient lists with weights (`200g chicken breast`, `White rice - 250 g`, `2 eggs`, `4 oz salmon`)
  parsed against a built-in food reference table
- Editable per-item breakdown: calories, protein, carbs, fat, fiber and added sugar; changing the weight rescales
  every value
- Single-number calorie estimates: foods with a wide range and typed ranges (`200-250 kcal`) resolve to the
  **higher** value
- Unrecognised foods are flagged for manual entry
- Optional photo estimates through a pluggable vision provider, feeding the same editable breakdown

### Daily summary
- Manual entry of smartwatch total and active calories
- End-of-day summary: calories eaten, protein, fiber, total burned, adjusted burn, active calories, deficit or
  surplus, and a **good day / bad day** verdict with reasons
- The summary reports totals only; individual foods are never listed
- Adjusted burn discounts a configurable share of active calories, since wearables tend to over-count them

## Architecture

```
React PWA (Vite)  ──HTTPS / JSON──►  Spring Boot REST API  ──JPA──►  H2 (dev) / PostgreSQL (prod)
   │                                    │
   └─ service worker, offline shell     ├─ ingredient parser + food reference table
                                        ├─ exercise catalog + suggestion engine
                                        ├─ daily summary calculator and verdict rules
                                        └─ PhotoAnalyzer interface (disabled by default)
```

```
backend/    Spring Boot API (com.onandon: workout, nutrition, day, seed, config)
frontend/   React PWA (pages, components, lib, tests)
docs/       Test scenarios and manual checks
render.yaml Render blueprint for the API
Dockerfile  Single image serving the API and the built PWA
```

### REST API

| Endpoint | Purpose |
|---|---|
| `GET /api/splits` | Splits and their muscle regions |
| `GET /api/exercises`, `GET /api/exercises/suggest` | Exercise catalog; one suggestion per region for the chosen equipment |
| `POST /api/workouts`, `GET /api/workouts`, `GET/DELETE /api/workouts/{id}` | Workout sessions |
| `POST /api/workouts/{id}/sets`, `DELETE /api/workouts/{id}/sets/{index}` | Set logging |
| `GET /api/workouts/{id}/volume` | Volume per exercise |
| `POST /api/meals/estimate` | Ingredient text to an itemised nutrient breakdown (nothing saved) |
| `POST /api/meals/estimate-photo` | Photo to an itemised breakdown, when a provider is configured |
| `GET/POST /api/meals`, `PUT/DELETE /api/meals/{id}` | Meals with editable items |
| `GET/PUT /api/days/{date}/burn` | Smartwatch total and active calories |
| `GET /api/days/{date}/summary` | Daily summary and verdict |
| `GET /api/days/stats`, `GET /api/health` | Active targets; health check |

## Getting started

Requirements: Java 21, Maven 3.9, Node 22.

```bash
# API with sample data preloaded (in-memory database)
cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev

# PWA with hot reload, proxying /api to localhost:8080
cd frontend && npm install && npm run dev -- --host
```

Open the printed network address on a phone on the same network and use **Add to Home Screen** to install it.
Without the `dev` profile, data is stored in `backend/data/` (gitignored).

### User profile configuration

Body measurements and goals are read from a local file that is never committed:

```bash
cp backend/personal-stats.example.json backend/personal-stats.local.json
```

| Field | Meaning |
|---|---|
| `goal` | `CUT`, `MAINTAIN` or `BULK` |
| `proteinPerKg` | Protein target = body weight × this value; a good day needs at least 90% of it |
| `rangeMin` / `rangeMax` | CUT: accepted deficit range. BULK: surplus range. MAINTAIN: `rangeMax` is the allowed swing |
| `activeBurnDiscount` | Share of active calories excluded from adjusted burn |

Without the file, neutral defaults from the example are used. `*.local.json` and `.env` files are gitignored.

## Testing

```bash
cd backend && mvn test       # unit, API and scenario tests
cd frontend && npm test      # component and helper tests
```

### Scenario tests

`backend/src/main/resources/seed/*.json` defines sample days: meals as ingredient text, smartwatch burn,
workout sets and the **expected verdict**. The same files seed the `dev` profile (dated relative to today) and
run end to end through the HTTP API in `DevScenarioTest`, which also asserts that summaries never contain food
names.

| Scenario | Expected |
|---|---|
| Chest + biceps, high protein, ~480 kcal deficit | GOOD |
| Legs day followed by a high-calorie dinner (surplus) | BAD |
| Shoulders, deficit but protein below target | BAD |
| Back + triceps on ~770 kcal (excessive deficit) | BAD |
| Day in progress, no smartwatch data yet | PENDING |

Additional edge cases live in `backend/src/test/resources/scenarios/`; adding a scenario means adding a JSON file.
The full test list and a manual device check are in [docs/TEST_SCENARIOS.md](docs/TEST_SCENARIOS.md).

## Deployment

```
pull request ──► CI: backend tests, frontend tests, Docker build
merge to main ─► CI ─► PWA to GitHub Pages
                     └► Render deploy hook ─► Spring Boot API on Render ─► Neon PostgreSQL
```

Every pull request runs `.github/workflows/ci.yml`. On merge to `main` the checks run again and, only if they
pass, both halves are deployed. Deploy steps whose settings are missing are skipped with a notice. All three
services offer free tiers; Render's free instances sleep when idle and take about a minute to wake.

### Setup

1. **Neon:** create a project and copy its PostgreSQL connection string.
2. **Render:** create a Blueprint from this repository. Render reads `render.yaml`; provide `DATABASE_URL` and,
   optionally, the photo estimate settings. Copy the generated `ONANDON_ACCESS_TOKEN` (the passcode the app asks
   for) and the service's deploy hook URL. Body stats can be supplied as a secret file named
   `personal-stats.local.json`.
3. **GitHub:** add the secret `RENDER_DEPLOY_HOOK_URL` and the variable `API_URL` (the Render address), set
   **Pages → Source** to GitHub Actions, and optionally require the `backend`, `frontend` and `docker` checks on
   `main`.

The PWA is then served at `https://<github-user>.github.io/<repository>/`. Set `ALLOWED_ORIGINS` on Render to
that origin.

### Configuration

| Variable | Where | Purpose |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Render | `postgres` switches from H2 to `DATABASE_URL` |
| `DATABASE_URL` | Render (secret) | PostgreSQL connection string (`postgresql://…` or `jdbc:postgresql://…`) |
| `DATABASE_USERNAME` / `DATABASE_PASSWORD` | Render (secret) | Only when the URL has no credentials |
| `ONANDON_ACCESS_TOKEN` | Render (generated) | Passcode required on every API call; blank disables the check (local only) |
| `ALLOWED_ORIGINS` | Render | Comma-separated origins allowed to call the API |
| `ANTHROPIC_API_KEY` | Render (secret) | Enables photo estimates together with `PHOTO_ESTIMATE_MODEL` |
| `PHOTO_ESTIMATE_MODEL` | Render | Vision model ID; photo estimates stay off until both are set |
| `PERSONAL_STATS_FILE` | Render | Path of the profile secret file |
| `RENDER_DEPLOY_HOOK_URL` | GitHub secret | Triggers a Render deploy after tests pass |
| `API_URL` | GitHub variable | API address compiled into the Pages build as `VITE_API_BASE` |

### Docker

A single image serves the API and the built PWA:

```bash
docker build -t onandon . && docker run -p 8080:8080 -e ONANDON_ACCESS_TOKEN=change-me onandon
```

## Photo estimates

Photo analysis sits behind the `PhotoAnalyzer` interface. The default `DisabledPhotoAnalyzer` reports that the
feature is not configured, and users enter ingredients instead. When `ANTHROPIC_API_KEY` and
`PHOTO_ESTIMATE_MODEL` are set, `VisionPhotoAnalyzer` sends the photo (resized on the device to about 1568 px)
and any typed notes to the vision model and maps the structured response into editable items. It applies the same
rules as manual entry: one calorie number per item, the higher estimate when uncertain, and typed details take
precedence over what the photo appears to show. Provider usage is billed per request.

Tests never call the provider: `VisionGateway` is a one-method interface replaced by a fake in tests.
