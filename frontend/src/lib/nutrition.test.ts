import { describe, expect, it } from 'vitest'
import { scaleToGrams, singleNumber, totals } from './nutrition'
import { fromKg } from './units'
import { item } from '../test/fixtures'

describe('nutrition helpers', () => {
  it('adds up every nutrient across items', () => {
    const t = totals([item({}), item({ name: 'rice', calories: 325, proteinG: 6.8, fiberG: 1 })])
    expect(t.calories).toBe(655)
    expect(t.proteinG).toBe(68.8)
    expect(t.fiberG).toBe(1)
  })
  it('scales all nutrients when grams change', () => {
    expect(scaleToGrams(item({}), 100)).toMatchObject({ grams: 100, calories: 165, proteinG: 31 })
  })
  it('leaves nutrients alone when the item had no weight', () => {
    expect(scaleToGrams(item({ grams: null }), 120)).toMatchObject({ grams: 120, calories: 330 })
  })
  it('turns a typed range into the higher single number', () => {
    expect(singleNumber('300-400')).toBe(400)
    expect(singleNumber('about 250 to 320 kcal')).toBe(320)
    expect(singleNumber('')).toBe(0)
  })
})

describe('units', () => {
  it('shows stored kg in pounds or kilos, to the nearest half', () => {
    expect(fromKg(20, 'LB')).toBe(44)
    expect(fromKg(22.7, 'KG')).toBe(22.5)
    expect(fromKg(null, 'LB')).toBeNull()
  })
})
