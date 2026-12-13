import type { DailySummary, EditableItem, Exercise, PlannedExercise } from '../lib/api'

export const goodDay: DailySummary = {
  date: '2026-12-10', caloriesEaten: 1750, proteinG: 146.4, fiberG: 31.2, totalBurned: 2900, activeCalories: 700,
  adjustedBurn: 2760, burnEstimated: false, balance: 1010, balanceLabel: 'DEFICIT', verdict: 'GOOD',
  reasons: ['Under your 1800 kcal target', 'Protein 146 g'], calorieTarget: 1800, proteinTargetG: 140, fiberTargetG: 30,
  workoutsLogged: 1,
}

export const noDataDay: DailySummary = {
  ...goodDay, caloriesEaten: 0, proteinG: 0, fiberG: 0, totalBurned: null, activeCalories: null, adjustedBurn: 2331,
  burnEstimated: true, balance: 2331, verdict: 'NO_DATA', reasons: ['No food logged yet'], workoutsLogged: 0,
}

export const item = (over: Partial<EditableItem>): EditableItem => ({
  name: 'chicken breast', grams: 200, calories: 330, proteinG: 62, carbsG: 0, fatG: 7.2, fiberG: 0, addedSugarG: 0,
  estimated: false, recognized: true, ...over,
})

export const exercise = (id: string, name: string, over: Partial<Exercise> = {}): Exercise => ({
  id, name, muscle: 'CHEST', region: 'Upper chest', equipment: 'DUMBBELL', machine: 'Incline bench', type: 'STRENGTH',
  sets: 3, repsLow: 8, repsHigh: 12, durationSec: null, restSec: 90, lowerBody: false,
  feel: `${name} feel`, cues: [`${name} cue`], wrongPlace: `${name} wrong place`, ...over,
})

export const plan: PlannedExercise[] = [
  {
    exercise: exercise('incline-db-press', 'Incline Dumbbell Press'),
    hint: { suggestedWeightKg: 22.68, suggestedReps: 10, message: 'Go for 10 reps at 50 lb' },
    lastTime: [{ id: 1, exerciseId: 'incline-db-press', exerciseName: 'Incline Dumbbell Press', setNumber: 1, reps: 9, weightKg: 22.68, durationSec: null, loggedAt: '' }],
  },
  { exercise: exercise('db-bench-press', 'Flat Dumbbell Bench Press', { region: 'Middle chest' }), hint: null, lastTime: [] },
]
