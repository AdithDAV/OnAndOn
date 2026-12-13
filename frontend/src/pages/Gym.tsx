import { useEffect, useState } from 'react'
import { api, type Equipment, type Profile, type SplitDay, type TodayPlan, type WorkoutSession } from '../lib/api'
import { WorkoutRunner } from '../components/WorkoutRunner'
import { fromKg, unitLabel } from '../lib/units'

const SPLITS: { id: SplitDay; label: string; areas: string }[] = [
  { id: 'CHEST_BICEPS', label: 'Chest + Biceps', areas: 'Upper · mid · lower chest · biceps' },
  { id: 'BACK_TRICEPS', label: 'Back + Triceps', areas: 'Lats · mid back · triceps' },
  { id: 'SHOULDERS', label: 'Shoulders', areas: 'Front · side · rear delts' },
  { id: 'LEGS', label: 'Legs', areas: 'Quads · hamstrings · glutes · calves' },
  { id: 'CARDIO_CORE', label: 'Cardio + Core', areas: 'Cardio machine · abs' },
]
const EQUIPMENT: { id: Equipment; label: string }[] = [
  { id: 'DUMBBELL', label: 'Dumbbells' }, { id: 'BARBELL', label: 'Barbell' }, { id: 'CABLE', label: 'Cables' },
  { id: 'MACHINE', label: 'Machines' }, { id: 'SMITH', label: 'Smith' }, { id: 'BODYWEIGHT', label: 'Bodyweight' },
  { id: 'CARDIO_MACHINE', label: 'Cardio' },
]

export function Gym({ date }: { date: string }) {
  const [profile, setProfile] = useState<Profile | null>(null)
  const [suggested, setSuggested] = useState<TodayPlan | null>(null)
  const [split, setSplit] = useState<SplitDay | null>(null)
  const [plan, setPlan] = useState<TodayPlan | null>(null)
  const [session, setSession] = useState<WorkoutSession | null>(null)
  const [history, setHistory] = useState<WorkoutSession[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.profile().then(setProfile).catch((e) => setError(e.message))
    api.plan().then((p) => { setSuggested(p); setSplit((s) => s ?? p.day) }).catch(() => {})
  }, [])
  useEffect(() => { api.workouts(date, date).then(setHistory).catch(() => setHistory([])) }, [date, session])

  const equipment = profile?.availableEquipment ?? []
  const unit = profile?.weightUnit ?? 'LB'

  async function toggle(eq: Equipment) {
    if (!profile) return
    const next = equipment.includes(eq) ? equipment.filter((e) => e !== eq) : [...equipment, eq]
    try { setProfile(await api.saveProfile({ ...profile, availableEquipment: next })) } catch (e) { setError((e as Error).message) }
  }

  async function start() {
    if (!split) return
    setError(null)
    try {
      const p = await api.plan(split, equipment)
      if (p.exercises.length === 0) { setError('No exercises for that equipment. Tick a few more.'); return }
      setSession(await api.startWorkout(date, split))
      setPlan(p)
    } catch (e) {
      setError((e as Error).message)
    }
  }

  if (session && plan) {
    return <WorkoutRunner sessionId={session.id} plan={plan.exercises} unit={unit} equipment={equipment}
      onFinish={() => { setSession(null); setPlan(null) }} />
  }

  return (
    <>
      <section className="card">
        <h3>Split</h3>
        {suggested && <p className="muted small">Up next in your rotation: <strong>{suggested.label}</strong>{suggested.lastTrained ? ` (last: ${SPLITS.find((s) => s.id === suggested.lastTrained)?.label})` : ''}</p>}
        <div className="split-grid">
          {SPLITS.map((s) => (
            <button key={s.id} type="button" className={`split ${split === s.id ? 'selected' : ''}`}
              aria-pressed={split === s.id} onClick={() => setSplit(s.id)}>
              <strong>{s.label}</strong>
              <span className="muted small">{s.areas}</span>
            </button>
          ))}
        </div>
        <h3>Machines and weights you have</h3>
        <div className="chips">
          {EQUIPMENT.map((e) => (
            <button key={e.id} type="button" className={`chip ${equipment.includes(e.id) ? 'on' : ''}`}
              aria-pressed={equipment.includes(e.id)} onClick={() => toggle(e.id)}>{e.label}</button>
          ))}
        </div>
        <button type="button" className="btn primary wide" disabled={!split} onClick={start}>Start workout</button>
        {error && <p className="warn">{error}</p>}
      </section>

      {history.length > 0 && (
        <section className="card">
          <h3>Logged this day</h3>
          {history.map((w) => (
            <div key={w.id} className="history">
              <strong>{SPLITS.find((s) => s.id === w.splitDay)?.label ?? w.splitDay}</strong>
              <span className="muted small"> · {w.sets.length} sets</span>
              <ul className="sets">
                {Object.entries(groupSets(w)).map(([name, sets]) => (
                  <li key={name}>{name}: {sets.map((s) => s.durationSec ? `${s.durationSec}s` : `${s.reps}×${fromKg(s.weightKg, unit) ?? 0}`).join(', ')} {unitLabel(unit)}</li>
                ))}
              </ul>
            </div>
          ))}
        </section>
      )}
    </>
  )
}

function groupSets(w: WorkoutSession) {
  const out: Record<string, WorkoutSession['sets']> = {}
  for (const s of w.sets) (out[s.exerciseName] ??= []).push(s)
  return out
}
