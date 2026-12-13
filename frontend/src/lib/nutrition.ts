import type { MealItem } from './api'

export type Nutrient = 'calories' | 'protein' | 'carbs' | 'fat' | 'fiber' | 'addedSugar'
export const NUTRIENTS: { key: Nutrient; label: string; unit: string }[] = [
  { key: 'calories', label: 'kcal', unit: '' },
  { key: 'protein', label: 'Protein', unit: 'g' },
  { key: 'carbs', label: 'Carbs', unit: 'g' },
  { key: 'fat', label: 'Fat', unit: 'g' },
  { key: 'fiber', label: 'Fiber', unit: 'g' },
  { key: 'addedSugar', label: 'Added sugar', unit: 'g' },
]

const r1 = (n: number) => Math.round(n * 10) / 10

export function totals(items: MealItem[]): Record<Nutrient, number> {
  const t = { calories: 0, protein: 0, carbs: 0, fat: 0, fiber: 0, addedSugar: 0 }
  for (const i of items) for (const k of Object.keys(t) as Nutrient[]) t[k] += Number(i[k]) || 0
  return { ...t, calories: Math.round(t.calories), protein: r1(t.protein), carbs: r1(t.carbs), fat: r1(t.fat), fiber: r1(t.fiber), addedSugar: r1(t.addedSugar) }
}

/** Changing the grams of an item scales every nutrient by the same ratio. */
export function scaleToGrams(item: MealItem, grams: number): MealItem {
  if (!item.grams || item.grams <= 0 || grams < 0) return { ...item, grams }
  const k = grams / item.grams
  return {
    ...item, grams,
    calories: Math.round(item.calories * k),
    protein: r1(item.protein * k), carbs: r1(item.carbs * k), fat: r1(item.fat * k),
    fiber: r1(item.fiber * k), addedSugar: r1(item.addedSugar * k),
  }
}

/** Typed "300-400" becomes 400: when unsure, the higher number. */
export function singleNumber(input: string): number {
  const nums = (input.match(/\d+(?:\.\d+)?/g) ?? []).map(Number)
  return nums.length ? Math.max(...nums) : 0
}

export function blankItem(): MealItem {
  return { name: '', grams: null, calories: 0, protein: 0, carbs: 0, fat: 0, fiber: 0, addedSugar: 0, estimated: true, recognized: true }
}
