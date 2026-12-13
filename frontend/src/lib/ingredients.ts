import { FOODS, type FoodRef } from './foodTable'
import type { EditableItem } from './api'

export interface Parsed { name: string; grams: number | null; count: number | null; manualCalories: number | null }

const NUM = '(\\d+(?:[.,]\\d+)?)'
const UNIT = '(g|gr|grams?|kg|ml|oz|ounces?)'
const MANUAL_KCAL = new RegExp(`^(.*?)[\\s:=-]*${NUM}(?:\\s*(?:-|–|to)\\s*${NUM})?\\s*(?:kcal|cal|calories)$`)
const AMOUNT_FIRST = new RegExp(`^${NUM}\\s*${UNIT}\\b\\s*(?:of\\s+)?(.+)$`)
const AMOUNT_LAST = new RegExp(`^(.+?)[\\s:=(-]*${NUM}\\s*${UNIT}\\)?$`)
const COUNT_FIRST = new RegExp(`^${NUM}\\s*x?\\s+(.+)$`)
const COUNT_LAST = new RegExp(`^(.+?)\\s*[x×]\\s*${NUM}$`)

const num = (s: string) => parseFloat(s.replace(',', '.'))
const clean = (s: string) => s.replace(/^[\s:=(-]+|[\s:=)-]+$/g, '').trim()

function toGrams(amount: number, unit: string): number {
  if (unit === 'kg') return amount * 1000
  if (unit.startsWith('o')) return Math.round(amount * 28.3495 * 10) / 10
  return amount // g, and ml treated as g for drinks
}

export function parseLine(raw: string): Parsed {
  const line = raw.trim().toLowerCase().replace(/^[-*•]\s*/, '').replace(/\s+/g, ' ')
  let m = MANUAL_KCAL.exec(line)
  if (m) {
    const low = num(m[2])
    return { name: clean(m[1]), grams: null, count: null, manualCalories: Math.max(low, m[3] ? num(m[3]) : low) }
  }
  if ((m = AMOUNT_FIRST.exec(line))) return { name: clean(m[3]), grams: toGrams(num(m[1]), m[2]), count: null, manualCalories: null }
  if ((m = AMOUNT_LAST.exec(line))) return { name: clean(m[1]), grams: toGrams(num(m[2]), m[3]), count: null, manualCalories: null }
  if ((m = COUNT_FIRST.exec(line))) return { name: clean(m[2]), grams: null, count: num(m[1]), manualCalories: null }
  if ((m = COUNT_LAST.exec(line))) return { name: clean(m[1]), grams: null, count: num(m[2]), manualCalories: null }
  return { name: clean(line), grams: null, count: null, manualCalories: null }
}

export function parseList(text: string): Parsed[] {
  return text.split(/[\n;,]/).filter((l) => l.trim()).map(parseLine)
}

const singular = (w: string) =>
  w.length > 4 && w.endsWith('oes') ? w.slice(0, -2) : w.length > 3 && w.endsWith('s') && !w.endsWith('ss') ? w.slice(0, -1) : w

export function normalize(s: string): string {
  return s.toLowerCase().replace(/yoghurt/g, 'yogurt').replace(/[^a-z ]/g, ' ').trim().split(/\s+/).filter(Boolean).map(singular).join(' ')
}

const TERMS: { term: string; food: FoodRef }[] = FOODS.flatMap((food) =>
  [food.name, ...food.aliases].map((t) => ({ term: normalize(t), food })))

/** Best (longest) whole-word match of a food name or alias inside the query. */
export function findFood(query: string): FoodRef | null {
  const q = ` ${normalize(query)} `
  let best: FoodRef | null = null
  let len = 0
  for (const { term, food } of TERMS) {
    if (term && q.includes(` ${term} `) && term.length > len) { best = food; len = term.length }
  }
  return best
}

const r1 = (n: number) => Math.round(n * 10) / 10
const DEFAULT_PORTION = 100

export function estimate(p: Parsed): EditableItem {
  const base = { name: p.name, grams: p.grams, proteinG: 0, carbsG: 0, fatG: 0, fiberG: 0, addedSugarG: 0 }
  if (p.manualCalories != null) return { ...base, calories: Math.round(p.manualCalories), estimated: true, recognized: true }
  const f = findFood(p.name)
  if (!f) return { ...base, calories: 0, estimated: true, recognized: false }
  let guessed = false
  let grams: number
  if (p.grams != null) grams = p.grams
  else {
    guessed = f.unitGrams == null || p.count == null
    grams = (p.count ?? 1) * (f.unitGrams ?? DEFAULT_PORTION)
  }
  const k = grams / 100
  return {
    name: p.name, grams,
    calories: Math.round(Math.max(f.kcalMin, f.kcalMax) * k),
    proteinG: r1(f.protein * k), carbsG: r1(f.carbs * k), fatG: r1(f.fat * k),
    fiberG: r1(f.fiber * k), addedSugarG: r1(f.addedSugar * k),
    estimated: f.kcalMax > f.kcalMin || guessed, recognized: true,
  }
}

export const estimateIngredients = (text: string) => parseList(text).map(estimate)
