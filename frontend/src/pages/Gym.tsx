import { useEffect, useState } from 'react'
import { api, type Equipment, type Split, type SplitInfo, type Suggestion, type WorkoutSession } from '../lib/api'
import { WorkoutRunner } from '../components/WorkoutRunner'

const ALL_EQUIPMENT: { id: Equipment; label: string }[] = [
  { id: 'DUMBBELL', label: 'Dumbbells' }, { id: 'BARBELL', label: 'Barbell' }, { id: 'CABLE', label: 'Cables' },
  { id: 'MACHINE', label: 'Machines' }, { id: 'SMITH', label: 'Smith' }, { id: 'BODYWEIGHT', label: 'Bodyweight' },
]

function loadEquipment(): Equipment[] {
  try { return JSON.parse(localStorage.getItem('equipment') ?? '') } catch { return ALL_EQUIPMENT.map((e) => e.id) }
}

export function Gym({ date }: { date: string }) {
  const [splits, setSplits] = useState<SplitInfo[]>([])
  const [split, setSplit] = useState<Split | null>(null)
  const [equipment, setEquipment] = useState<Equipment[]>(loadEquipment)
  const [plan, setPlan] = useState<Suggestion[] | null>(null)
  const [session, setSession] = useState<WorkoutSession | null>(null)
  const [history, setHistory] = useState<WorkoutSession[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => { api.splits().then(setSplits).catch((e) => setError(e.message)) }, [])
  useEffect(() => { api.workouts(date).then(setHistory).catch(() => setHistory([])) }, [date, session])

  function toggle(eq: Equipment) {
    const next = equipment.includes(eq) ? equipment.filter((e) => e !== eq) : [...equipment, eq]
    localStorage.setItem('equipment', JSON.stringify(next))
    setEquipment(next)
  }

  async function start() {
    if (!split) return
    setError(null)
    try {
      const p = await api.suggest(split, equipment)
      if (p.length === 0) { setError('No exercises for that equipment. Tick a few more.'); return }
      setPlan(p)
      setSession(await api.startWorkout(date, split))
    } catch (e) {
      setError((e as Error).message)
    }
  }

  if (session && plan) {
    return <WorkoutRunner sessionId={session.id} plan={plan} onFinish={() => { setSession(null); setPlan(null) }} />
  }

  return (
    <>
      <section className="card">
        <h3>Today's split</h3>
        <div className="split-grid">
          {splits.map((s) => (
            <button key={s.id} type="button" className={`split ${split === s.id ? 'selected' : ''}`}
              aria-pressed={split === s.id} onClick={() => setSplit(s.id)}>
              <strong>{s.label}</strong>
              <span className="muted small">{s.regions.join(' · ')}</span>
            </button>
          ))}
        </div>
        <h3>Available equipment</h3>
        <div className="chips">
          {ALL_EQUIPMENT.map((e) => (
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
              <strong>{splits.find((s) => s.id === w.split)?.label ?? w.split}</strong>
              <span className="muted small"> · {w.sets.length} sets</span>
              <ul className="sets">
                {Object.entries(groupSets(w)).map(([name, sets]) => (
                  <li key={name}>{name}: {sets.map((s) => `${s.reps}×${s.weight}${s.unit}`).join(', ')}</li>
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
