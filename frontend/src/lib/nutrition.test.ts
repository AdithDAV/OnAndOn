import { describe, expect, it } from 'vitest'
import { scaleToGrams, singleNumber, totals } from './nutrition'
import { item } from '../test/fixtures'

describe('nutrition helpers', () => {
  it('adds up every nutrient across items', () => {
    const t = totals([item({}), item({ name: 'rice', grams: 250, calories: 325, protein: 6.8, carbs: 70.5, fat: 0.8, fiber: 1 })])
    expect(t.calories).toBe(655)
    expect(t.protein).toBe(68.8)
    expect(t.fiber).toBe(1)
  })

  it('scales all nutrients when grams change', () => {
    const half = scaleToGrams(item({}), 100)
    expect(half.grams).toBe(100)
    expect(half.calories).toBe(165)
    expect(half.protein).toBe(31)
  })

  it('leaves nutrients alone when the item had no weight', () => {
    const scaled = scaleToGrams(item({ grams: null }), 120)
    expect(scaled.calories).toBe(330)
    expect(scaled.grams).toBe(120)
  })

  it('turns a typed range into the higher single number', () => {
    expect(singleNumber('300-400')).toBe(400)
    expect(singleNumber('about 250 to 320 kcal')).toBe(320)
    expect(singleNumber('180')).toBe(180)
    expect(singleNumber('')).toBe(0)
  })
})
