import type { WeightUnit } from './api'

const LB_PER_KG = 2.20462

/** Weights are stored in kg; show them in the profile's unit, rounded to the nearest 0.5. */
export function fromKg(kg: number | null | undefined, unit: WeightUnit): number | null {
  if (kg == null) return null
  const v = unit === 'LB' ? kg * LB_PER_KG : kg
  return Math.round(v * 2) / 2
}

export const unitLabel = (unit: WeightUnit) => (unit === 'LB' ? 'lb' : 'kg')
