import type { DaySummary, MealItem, Suggestion } from '../lib/api'

export const goodDay: DaySummary = {
  date: '2026-12-10', caloriesEaten: 2411, protein: 193.4, proteinTarget: 144, fiber: 33.1, fiberTarget: 30,
  carbs: 250, fat: 70, addedSugar: 4, totalBurned: 3100, activeCalories: 850, adjustedBurn: 2888,
  balance: -477, balanceType: 'DEFICIT', balanceAmount: 477, verdict: 'GOOD',
  reasons: ['Deficit of 477 kcal is on target', 'Protein 193 g of 144 g target'], workoutSets: 11,
}

export const pendingDay: DaySummary = {
  ...goodDay, totalBurned: null, activeCalories: null, adjustedBurn: null, balance: null, balanceType: null,
  balanceAmount: null, verdict: 'PENDING', reasons: ['Add your Apple Watch total and active calories to get a verdict'],
}

export const item = (over: Partial<MealItem>): MealItem => ({
  name: 'chicken breast', grams: 200, calories: 330, protein: 62, carbs: 0, fat: 7.2, fiber: 0, addedSugar: 0,
  estimated: false, recognized: true, ...over,
})

const ex = (id: string, name: string, region: string) => ({
  id, name, split: 'CHEST_BICEPS' as const, muscleGroup: 'chest', region, equipment: 'DUMBBELL' as const,
  cues: [`${name} cue`], feelIt: `${name} feel`,
})

export const plan: Suggestion[] = [
  { region: 'Upper chest', muscleGroup: 'chest', exercise: ex('incline-db-press', 'Incline Dumbbell Press', 'Upper chest'), alternatives: [ex('incline-smith-press', 'Incline Smith Press', 'Upper chest')] },
  { region: 'Mid chest', muscleGroup: 'chest', exercise: ex('flat-db-press', 'Flat Dumbbell Press', 'Mid chest'), alternatives: [] },
]
