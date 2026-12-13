export type SplitDay = 'CHEST_BICEPS' | 'BACK_TRICEPS' | 'LEGS' | 'SHOULDERS' | 'CARDIO_CORE'
export type Equipment = 'DUMBBELL' | 'BARBELL' | 'CABLE' | 'MACHINE' | 'SMITH' | 'BODYWEIGHT' | 'CARDIO_MACHINE'
export type WeightUnit = 'LB' | 'KG'
export type MealType = 'BREAKFAST' | 'LUNCH' | 'DINNER' | 'SNACK' | 'DRINK'
export type Verdict = 'GOOD' | 'BAD' | 'NO_DATA'

export interface Exercise {
  id: string; name: string; muscle: string; region: string; equipment: Equipment; machine: string | null
  type: 'STRENGTH' | 'TIMED' | 'CARDIO'; sets: number; repsLow: number; repsHigh: number
  durationSec: number | null; restSec: number; lowerBody: boolean; feel: string; cues: string[]; wrongPlace: string | null
}
export interface WorkoutSet {
  id: number; exerciseId: string; exerciseName: string; setNumber: number; reps: number
  weightKg: number | null; durationSec: number | null; loggedAt: string
}
export interface ProgressionHint { suggestedWeightKg: number | null; suggestedReps: number; message: string }
export interface PlannedExercise { exercise: Exercise; hint: ProgressionHint | null; lastTime: WorkoutSet[] }
export interface TodayPlan {
  day: SplitDay; label: string; lastTrained: SplitDay | null; exercises: PlannedExercise[]; missingRegions: string[]
}
export interface WorkoutSession {
  id: number; date: string; splitDay: SplitDay; startedAt: string; endedAt: string | null; notes: string | null; sets: WorkoutSet[]
}

export interface FoodItem {
  name: string; grams: number | null; calories: number; proteinG: number; carbsG: number; fatG: number
  fiberG: number; addedSugarG: number
}
/** A food item while it is being edited: also says whether it was estimated or not recognised. */
export interface EditableItem extends FoodItem { estimated: boolean; recognized: boolean }
export interface FoodEntry {
  id: number; date: string; mealType: MealType; name: string; calories: number; proteinG: number; fiberG: number
  carbsG: number; fatG: number; addedSugarG: number; items: FoodItem[]; source: 'PHOTO' | 'MANUAL'; notes: string | null
}
export interface FoodEstimate { mealName: string; items: FoodItem[]; notes: string | null }

export interface DailyActivity { date: string; totalBurned: number | null; activeCalories: number | null; steps: number | null; weightKg: number | null }
export interface DailySummary {
  date: string; caloriesEaten: number; proteinG: number; fiberG: number
  totalBurned: number | null; activeCalories: number | null; adjustedBurn: number | null; burnEstimated: boolean
  balance: number | null; balanceLabel: string | null; verdict: Verdict; reasons: string[]
  calorieTarget: number; proteinTargetG: number; fiberTargetG: number; workoutsLogged: number
}
export interface Profile {
  id: number; name: string | null; age: number | null; heightCm: number | null; currentWeightKg: number | null
  goalWeightKg: number | null; sex: 'MALE' | 'FEMALE' | null; weightUnit: WeightUnit
  dailyCalorieTarget: number; proteinTargetG: number; fiberTargetG: number; addedSugarLimitG: number; stepGoal: number
  goalDate: string | null; dietaryNotes: string | null; availableEquipment: Equipment[]; activeBurnFactor: number
}

export class ApiError extends Error {
  readonly status: number
  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }
}

export const TOKEN_KEY = 'onandon.token'
const BASE = ((import.meta.env.VITE_API_URL as string | undefined) ?? '').replace(/\/$/, '')

async function call<T>(path: string, init: RequestInit = {}, retried = false): Promise<T> {
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) headers['X-App-Token'] = token
  let res: Response
  try {
    res = await fetch(BASE + path, { ...init, headers })
  } catch {
    throw new ApiError(0, 'Cannot reach the server. If it was asleep, wait a minute and try again.')
  }
  if (res.status === 401 && !retried) {
    const entered = window.prompt('Access token for your OnAndOn server')
    if (entered) {
      localStorage.setItem(TOKEN_KEY, entered.trim())
      return call<T>(path, init, true)
    }
  }
  if (!res.ok) {
    let message = `${res.status} ${res.statusText}`
    try { message = (await res.json()).message ?? message } catch { /* keep status text */ }
    throw new ApiError(res.status, message)
  }
  return res.status === 204 ? (undefined as T) : res.json()
}

const send = (method: string, body?: unknown): RequestInit => ({ method, body: body === undefined ? undefined : JSON.stringify(body) })

export const toFoodItem = ({ estimated: _e, recognized: _r, ...item }: EditableItem): FoodItem => item

export const api = {
  profile: () => call<Profile>('/api/profile'),
  saveProfile: (p: Profile) => call<Profile>('/api/profile', send('PUT', p)),

  plan: (day?: SplitDay, equipment?: Equipment[]) => {
    const q = new URLSearchParams()
    if (day) q.set('day', day)
    if (equipment?.length) q.set('equipment', equipment.join(','))
    return call<TodayPlan>(`/api/workouts/plan?${q}`)
  },
  alternatives: (id: string, equipment?: Equipment[]) =>
    call<Exercise[]>(`/api/exercises/${id}/alternatives${equipment?.length ? `?equipment=${equipment.join(',')}` : ''}`),
  startWorkout: (date: string, splitDay: SplitDay) => call<WorkoutSession>('/api/workouts', send('POST', { date, splitDay })),
  workouts: (from: string, to: string) => call<WorkoutSession[]>(`/api/workouts?from=${from}&to=${to}`),
  logSet: (id: number, exerciseId: string, reps: number, weight: number | null, durationSec?: number | null) =>
    call<WorkoutSet>(`/api/workouts/${id}/sets`, send('POST', { exerciseId, reps, weight, durationSec: durationSec ?? null })),
  deleteSet: (id: number, setId: number) => call<void>(`/api/workouts/${id}/sets/${setId}`, send('DELETE')),
  finishWorkout: (id: number) => call<WorkoutSession>(`/api/workouts/${id}/finish`, send('PUT')),

  food: (date: string) => call<FoodEntry[]>(`/api/food?date=${date}`),
  saveFood: (entry: Omit<FoodEntry, 'id' | 'calories' | 'proteinG' | 'fiberG' | 'carbsG' | 'fatG' | 'addedSugarG'>) =>
    call<FoodEntry>('/api/food', send('POST', entry)),
  updateFood: (id: number, entry: Omit<FoodEntry, 'id' | 'calories' | 'proteinG' | 'fiberG' | 'carbsG' | 'fatG' | 'addedSugarG'>) =>
    call<FoodEntry>(`/api/food/${id}`, send('PUT', entry)),
  deleteFood: (id: number) => call<void>(`/api/food/${id}`, send('DELETE')),
  estimatePhoto: (imageBase64: string, imageMediaType: string, description?: string) =>
    call<FoodEstimate>('/api/food/estimate', send('POST', { imageBase64, imageMediaType, description })),

  activity: (date: string) => call<DailyActivity>(`/api/activity/${date}`),
  saveActivity: (date: string, totalBurned: number | null, activeCalories: number | null, steps: number | null, weight: number | null) =>
    call<DailyActivity>(`/api/activity/${date}`, send('PUT', { totalBurned, activeCalories, steps, weight })),
  summary: (date: string) => call<DailySummary>(`/api/summary/${date}`),
}
