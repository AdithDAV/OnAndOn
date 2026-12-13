# OnAndOn

A phone-first fitness tracker: gym sessions by muscle-group split, food logging with a full
nutrient breakdown, and an end-of-day verdict built from your Apple Watch burn.

- **Front end:** React + TypeScript + Vite, installable as a PWA (Add to Home Screen)
- **Back end:** Java 21, Spring Boot 3, JPA (H2 locally, Postgres optional)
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
- Photo button: takes a picture of the plate. Automatic recognition needs a paid vision API and is
  **off by default** (see below), so for now you type the ingredients next to the photo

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

## Deploy

One Docker image: the React build is served by Spring Boot.

```bash
docker build -t onandon . && docker run -p 8080:8080 -e ONANDON_ACCESS_TOKEN=pick-a-passcode onandon
```

`render.yaml` is a Render Blueprint on the **free** plan. Set `ONANDON_ACCESS_TOKEN` on any public
deployment; the app asks for it once and remembers it. Upload your stats as a Render *Secret File*
named `personal-stats.local.json`. The free plan's disk is wiped on restart, so set
`SPRING_DATASOURCE_URL` / `_USERNAME` / `_PASSWORD` to a hosted Postgres to keep history.

## Photo recognition (optional, paid)

`PhotoAnalyzer` is the hook. The default `DisabledPhotoAnalyzer` returns "not configured". A vision
model implementation (it turns the photo into `150g chicken breast` lines that go through the same
estimator) needs an API key with usage costs, so it is not wired in.
