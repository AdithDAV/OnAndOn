# Test scenarios

Three layers: automated backend tests, automated frontend tests, and a short manual pass on your phone
after each deploy. CI runs the first two on every pull request and on every push to `main`.

```bash
cd backend && mvn test      # JUnit 5 + MockMvc
cd frontend && npm test     # Vitest + Testing Library
```

## 1. Sample days (end to end)

Each file in `backend/src/main/resources/seed/` is one day: meals typed as ingredient text, Apple Watch
total and active burn, the workout sets and the **expected verdict**. `DevScenarioTest` posts every
file through the real HTTP API and checks the verdict, and that the summary never names a food.
The same files fill the database when you run with the `dev` profile.

| File | Day | Expected |
|---|---|---|
| `01-chest-biceps-on-target-cut.json` | Chest + biceps, high protein, about 480 kcal deficit | GOOD |
| `02-legs-pizza-night.json` | Legs, pizza night, ends in a surplus | BAD |
| `03-shoulders-low-protein.json` | Shoulders, deficit but protein under 90% of target | BAD |
| `04-back-triceps-crash-deficit.json` | Back + triceps on about 770 kcal, deficit too deep | BAD |
| `05-today-in-progress.json` | Today, watch burn not entered yet | PENDING |

Test-only edge cases sit in `backend/src/test/resources/scenarios/`. Add a scenario by adding a file.

## 2. Backend tests

| Test class | What it proves |
|---|---|
| `IngredientParserTest` | `200g chicken`, `White rice - 250 g`, `2 eggs`, `4 oz salmon`, ranges like `200-250 kcal` |
| `NutritionEstimatorTest` | Per-item macros, unknown foods flagged, variable foods and ranges take the higher number |
| `DaySummaryCalculatorTest` | Adjusted burn = total − 25% of active, deficit/surplus, GOOD/BAD/PENDING rules |
| `PersonalStatsProviderTest` | Body stats load from the gitignored file, with neutral defaults when it is missing |
| `ExerciseCatalogTest` | One exercise per region for each split, filtered by the equipment you tick, swaps |
| `ApiTest` | Splits and equipment filtering, unknown foods flagged, edited items saved as typed, watch burn checks, set numbering |
| `AccessTokenTest` | Requests without the passcode get 401 once `ONANDON_ACCESS_TOKEN` is set |
| `VisionPhotoAnalyzerTest` | Photo estimates with the model mocked: one number per item, rounded **up**, typed notes passed on, no food gives a reason, unsupported or oversized pictures refused without calling the model |
| `PhotoApiTest` | The photo endpoint turns the model's items into editable ingredient lines, and returns errors as a readable note |
| `PhotoEstimateWiringTest` | A key in `ANTHROPIC_API_KEY` plus `PHOTO_ESTIMATE_MODEL` switches the photo estimator on; missing either keeps it off |
| `PhotoEstimateKeyWithoutModelTest` | A key without `PHOTO_ESTIMATE_MODEL` keeps photos off instead of guessing a model |
| `HostingTest` | `/api/health` needs no passcode; the GitHub Pages origin gets CORS headers (also on a 401); other origins are refused |
| `DatabaseUrlTest` | A Neon `postgresql://user:pass@host/db` string becomes a JDBC URL with `sslmode=require` |
| `DevScenarioTest` | The five sample days above, end to end |

No test calls the real API or needs a key.

## 3. Frontend tests

| File | What it proves |
|---|---|
| `nutrition.test.ts` | Totals, rescaling by grams, and a typed range becoming the higher number |
| `MealEditor.test.tsx` | Per-item breakdown, editing a number updates the total, grams rescale an item, unknown foods flagged, add and remove items |
| `SummaryCard.test.tsx` | The end-of-day numbers and verdict, waiting for watch numbers, a bad day for a surplus |
| `WorkoutRunner.test.tsx` | One exercise at a time with form cues and where to feel it, logging sets, Swap and Next |
| `api.test.ts` | A photo is sent with what you typed next to it as a hint |
| `image.test.ts` | Photos the browser can't shrink are sent as they are |

## 4. Manual check on your phone (after each deploy)

1. Open the GitHub Pages address in Safari. The first load can take about a minute while Render wakes up.
2. Enter the passcode once. Reload: it should not ask again.
3. **Share → Add to Home Screen**, then open it from the icon. It should open full screen.
4. Food: type `200g chicken breast, 250g white rice`. The breakdown appears and is editable.
5. Food: type `Cava bowl` and take a photo of a plate. Items appear with one calorie number each
   (only when `ANTHROPIC_API_KEY` is set on Render; otherwise a note says photos are off).
6. Gym: pick Chest + Biceps, tick your equipment, log two sets, press Next.
7. Today: enter Apple Watch total and active calories. The summary shows calories eaten, protein,
   fiber, total burned, adjusted burn, active, deficit or surplus and a verdict, and no food names.
8. Close the app, open it a day later: yesterday's day is still there (Neon keeps the data).
