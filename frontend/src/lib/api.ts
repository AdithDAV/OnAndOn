export type Split = 'CHEST_BICEPS' | 'BACK_TRICEPS' | 'SHOULDERS' | 'LEGS'
export type Equipment = 'BARBELL' | 'DUMBBELL' | 'CABLE' | 'MACHINE' | 'SMITH' | 'BODYWEIGHT'
export type Unit = 'kg' | 'lb'

export interface SplitInfo { id: Split; label: string; regions: string[] }
export interface Exercise {
  id: string; name: string; split: Split; muscleGroup: string; region: string
  equipment: Equipment; machine?: string | null; cues: string[]; feelIt: string
}
export interface Suggestion { region: string; muscleGroup: string; exercise: Exercise; alternatives: Exercise[] }
export interface LoggedSet { exerciseId: string; exerciseName: string; setNumber: number; reps: number; weight: number; unit: Unit }
export interface WorkoutSession { id: number; date: string; split: Split; sets: LoggedSet[] }

export interface MealItem {
  name: string; grams: number | null; calories: number; protein: number; carbs: number; fat: number
  fiber: number; addedSugar: number; estimated: boolean; recognized: boolean
}
export interface Meal { id: number; date: string; name: string; items: MealItem[]; calories: number }
export interface PhotoResult { configured: boolean; ingredients: string | null; items: MealItem[]; message: string | null }

export type Verdict = 'GOOD' | 'BAD' | 'PENDING'
export interface DaySummary {
  date: string; caloriesEaten: number; protein: number; proteinTarget: number; fiber: number; fiberTarget: number
  carbs: number; fat: number; addedSugar: number
  totalBurned: number | null; activeCalories: number | null; adjustedBurn: number | null
  balance: number | null; balanceType: 'DEFICIT' | 'SURPLUS' | null; balanceAmount: number | null
  verdict: Verdict; reasons: string[]; workoutSets: number
}
export interface Burn { date: string; totalBurn: number; activeBurn: number }

/** Joins the API address and a path without doubling the slash, e.g. when API_URL ends in "/". */
export function apiUrl(base: string, path: string): string {
  return base.replace(/\/+$/, '') + path
}

const BASE = (import.meta.env.VITE_API_BASE as string | undefined) ?? ''

const TOKEN_KEY = 'accessToken'

async function call<T>(path: string, init?: RequestInit, retried = false): Promise<T> {
  const token = localStorage.getItem(TOKEN_KEY)
  const headers: Record<string, string> = init?.body instanceof FormData ? {} : { 'Content-Type': 'application/json' }
  if (token) headers['X-Access-Token'] = token
  const res = await fetch(apiUrl(BASE, path), { ...init, headers })
  if (res.status === 401 && !retried) {
    const entered = window.prompt('Passcode for this OnAndOn server')
    if (entered) {
      localStorage.setItem(TOKEN_KEY, entered)
      return call<T>(path, init, true)
    }
  }
  if (!res.ok) {
    let msg = `${res.status} ${res.statusText}`
    try { msg = (await res.json()).message ?? msg } catch { /* keep status text */ }
    throw new Error(msg)
  }
  return res.status === 204 ? (undefined as T) : res.json()
}

const json = (method: string, body: unknown): RequestInit => ({ method, body: JSON.stringify(body) })

export const api = {
  splits: () => call<SplitInfo[]>('/api/splits'),
  suggest: (split: Split, equipment: Equipment[]) =>
    call<Suggestion[]>(`/api/exercises/suggest?split=${split}&equipment=${equipment.join(',')}`),
  startWorkout: (date: string, split: Split) => call<WorkoutSession>('/api/workouts', json('POST', { date, split })),
  workouts: (date: string) => call<WorkoutSession[]>(`/api/workouts?date=${date}`),
  logSet: (id: number, exerciseId: string, reps: number, weight: number, unit: Unit) =>
    call<LoggedSet>(`/api/workouts/${id}/sets`, json('POST', { exerciseId, reps, weight, unit })),
  deleteSet: (id: number, index: number) => call<WorkoutSession>(`/api/workouts/${id}/sets/${index}`, { method: 'DELETE' }),

  estimate: (ingredients: string) => call<MealItem[]>('/api/meals/estimate', json('POST', { ingredients })),
  estimatePhoto: (photo: File, hint?: string) => {
    const form = new FormData()
    form.append('photo', photo)
    if (hint?.trim()) form.append('hint', hint.trim())
    return call<PhotoResult>('/api/meals/estimate-photo', { method: 'POST', body: form })
  },
  meals: (date: string) => call<Meal[]>(`/api/meals?date=${date}`),
  saveMeal: (date: string, name: string, items: MealItem[]) => call<Meal>('/api/meals', json('POST', { date, name, items })),
  updateMeal: (id: number, date: string, name: string, items: MealItem[]) =>
    call<Meal>(`/api/meals/${id}`, json('PUT', { date, name, items })),
  deleteMeal: (id: number) => call<void>(`/api/meals/${id}`, { method: 'DELETE' }),

  summary: (date: string) => call<DaySummary>(`/api/days/${date}/summary`),
  burn: (date: string) => call<Burn>(`/api/days/${date}/burn`),
  setBurn: (date: string, totalBurn: number, activeBurn: number) =>
    call<Burn>(`/api/days/${date}/burn`, json('PUT', { totalBurn, activeBurn })),
}
