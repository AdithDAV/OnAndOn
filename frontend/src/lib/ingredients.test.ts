import { describe, expect, it } from 'vitest'
import { estimateIngredients, findFood, parseLine, parseList } from './ingredients'

describe('parseLine', () => {
  it('reads grams before the name', () => {
    expect(parseLine('150g chicken breast')).toEqual({ name: 'chicken breast', grams: 150, count: null, manualCalories: null })
  })
  it('reads grams after the name with a dash', () => {
    expect(parseLine('White rice - 200 g')).toMatchObject({ name: 'white rice', grams: 200 })
  })
  it('converts kg and oz', () => {
    expect(parseLine('0.25kg oats').grams).toBe(250)
    expect(parseLine('4 oz salmon').grams).toBeCloseTo(113.4, 1)
  })
  it('reads piece counts', () => {
    expect(parseLine('2 eggs')).toMatchObject({ name: 'eggs', count: 2, grams: null })
  })
  it('keeps the higher number of a typed calorie range', () => {
    expect(parseLine('protein bar: 200-250 kcal')).toMatchObject({ name: 'protein bar', manualCalories: 250 })
  })
  it('splits on new lines and commas', () => {
    expect(parseList('150g chicken breast\n200g rice, 1 banana\n\n').map((p) => p.name)).toEqual(['chicken breast', 'rice', 'banana'])
  })
})

describe('findFood', () => {
  it('matches plurals, aliases and British spelling', () => {
    expect(findFood('bananas')?.name).toBe('banana')
    expect(findFood('greek yoghurt')?.name).toBe('greek yogurt')
    expect(findFood('roti')?.name).toBe('chapati')
  })
  it('prefers the longest match', () => {
    expect(findFood('brown rice')?.name).toBe('brown rice')
    expect(findFood('chicken curry')?.name).toBe('curry')
  })
  it('returns null for unknown foods', () => {
    expect(findFood('dragonfruit jam')).toBeNull()
  })
})

describe('estimateIngredients', () => {
  it('scales per-100 g values by weight', () => {
    const [item] = estimateIngredients('200g chicken breast')
    expect(item).toMatchObject({ name: 'chicken breast', grams: 200, calories: 330, proteinG: 62, recognized: true, estimated: false })
  })
  it('uses the typical piece weight for counts', () => {
    expect(estimateIngredients('2 eggs')[0]).toMatchObject({ grams: 100, calories: 143 })
  })
  it('uses the higher calorie number for foods that vary', () => {
    const [pizza] = estimateIngredients('100g pizza')
    expect(pizza.calories).toBe(300)
    expect(pizza.estimated).toBe(true)
  })
  it('flags unknown foods with zeros for the user to fill in', () => {
    expect(estimateIngredients('100g mystery stew')[0]).toMatchObject({ recognized: false, calories: 0, grams: 100 })
  })
  it('reports fiber and added sugar', () => {
    const [oats, honey] = estimateIngredients('80g oats\n20g honey')
    expect(oats.fiberG).toBeGreaterThan(8)
    expect(oats.addedSugarG).toBe(0)
    expect(honey.addedSugarG).toBeGreaterThan(15)
  })
})
