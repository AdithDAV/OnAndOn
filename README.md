# OnAndOn: gym and calorie tracker

A mobile-first web app for logging gym sessions and food, with a daily summary that shows calories eaten, protein, fiber, Apple Watch burn (adjusted), deficit or surplus, and a good-or-bad-day verdict.

- **Backend:** Java 21, Spring Boot 4.2, JPA (H2 file database by default, Postgres via `DATABASE_URL`).
- **Frontend:** React (to be built in `frontend/`), installable on a phone as a PWA.
- **Shared:** `shared/exercises.json` (exercise library) and `shared/sample-data.json` (a sample week).

## Run the backend

```bash
cd backend
mvn test                              # 62 tests
LOAD_SAMPLE_DATA=true mvn spring-boot:run   # http://localhost:8080
```

## Environment variables

| Variable | What it does |
|---|---|
| `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` | Use Postgres instead of the local H2 file |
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

## Still to do

- React mobile app (dashboard, guided workout, food entry with editable breakdown, watch numbers, weight trend, settings), built test-first with Vitest.
- Photo calorie estimates (choose a vision provider; the key goes in an environment variable, never in git).
- `docs/TEST_SCENARIOS.md`, CI, and hosting.
