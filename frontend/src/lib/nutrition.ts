import type { EditableItem, FoodItem } from './api'

export type Nutrient = 'calories' | 'proteinG' | 'carbsG' | 'fatG' | 'fiberG' | 'addedSugarG'
export const NUTRIENTS: { key: Nutrient; label: string }[] = [
  { key: 'calories', label: 'kcal' },
  { key: 'proteinG', label: 'Protein' },
  { key: 'carbsG', label: 'Carbs' },
  { key: 'fatG', label: 'Fat' },
  { key: 'fiberG', label: 'Fiber' },
  { key: 'addedSugarG', label: 'Added sugar' },
]

const r1 = (n: number) => Math.round(n * 10) / 10

export function totals(items: FoodItem[]): Record<Nutrient, number> {
  const t: Record<Nutrient, number> = { calories: 0, proteinG: 0, carbsG: 0, fatG: 0, fiberG: 0, addedSugarG: 0 }
  for (const i of items) for (const k of Object.keys(t) as Nutrient[]) t[k] += Number(i[k]) || 0
  return { calories: Math.round(t.calories), proteinG: r1(t.proteinG), carbsG: r1(t.carbsG), fatG: r1(t.fatG), fiberG: r1(t.fiberG), addedSugarG: r1(t.addedSugarG) }
}

/** Changing an item's grams scales every nutrient by the same ratio. */
export function scaleToGrams(item: EditableItem, grams: number): EditableItem {
  if (!item.grams || item.grams <= 0 || grams < 0) return { ...item, grams }
  const k = grams / item.grams
  return {
    ...item, grams,
    calories: Math.round(item.calories * k),
    proteinG: r1(item.proteinG * k), carbsG: r1(item.carbsG * k), fatG: r1(item.fatG * k),
    fiberG: r1(item.fiberG * k), addedSugarG: r1(item.addedSugarG * k),
  }
}

/** Typed "300-400" becomes 400: when unsure, the higher number. */
export function singleNumber(input: string): number {
  const nums = (input.match(/\d+(?:\.\d+)?/g) ?? []).map(Number)
  return nums.length ? Math.max(...nums) : 0
}

export const blankItem = (): EditableItem => ({
  name: '', grams: null, calories: 0, proteinG: 0, carbsG: 0, fatG: 0, fiberG: 0, addedSugarG: 0, estimated: true, recognized: true,
})

export const asEditable = (item: FoodItem): EditableItem => ({ ...item, estimated: false, recognized: true })
