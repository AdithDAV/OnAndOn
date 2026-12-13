import { useState } from 'react'
import { api, type Equipment, type Exercise, type PlannedExercise, type WeightUnit, type WorkoutSet } from '../lib/api'
import { fromKg, unitLabel } from '../lib/units'

interface Props {
  sessionId: number
  plan: PlannedExercise[]
  unit: WeightUnit
  equipment: Equipment[]
  onFinish: () => void
}

const EQUIPMENT: Record<Equipment, string> = {
  BARBELL: 'Barbell', DUMBBELL: 'Dumbbells', CABLE: 'Cable', MACHINE: 'Machine', SMITH: 'Smith machine',
  BODYWEIGHT: 'Bodyweight', CARDIO_MACHINE: 'Cardio machine',
}

export function WorkoutRunner({ sessionId, plan, unit, equipment, onFinish }: Props) {
  const [step, setStep] = useState(0)
  const [swaps, setSwaps] = useState<Record<number, Exercise>>({})
  const [logged, setLogged] = useState<WorkoutSet[]>([])
  const [reps, setReps] = useState('')
  const [weight, setWeight] = useState('')
  const [seconds, setSeconds] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const planned = plan[step]
  const ex = swaps[step] ?? planned.exercise
  const swapped = Boolean(swaps[step])
  const hint = swapped ? null : planned.hint
  const lastTime = swapped ? [] : planned.lastTime
  const timed = ex.type !== 'STRENGTH'
  const u = unitLabel(unit)
  const setsForEx = logged.filter((s) => s.exerciseId === ex.id)
  const last = step === plan.length - 1

  async function logSet(e: React.FormEvent) {
    e.preventDefault()
    const r = parseInt(reps || '0', 10)
    const w = weight.trim() === '' ? null : parseFloat(weight)
    const d = seconds.trim() === '' ? null : parseInt(seconds, 10)
    if (timed ? !d : !r) { setError(timed ? 'Enter how long, in seconds' : 'Enter reps'); return }
    setError(null)
    try {
      const set = await api.logSet(sessionId, ex.id, r, w, timed ? d : null)
      setLogged((l) => [...l, set])
    } catch (err) {
      setError((err as Error).message)
    }
  }

  async function swap() {
    try {
      const options = await api.alternatives(planned.exercise.id, equipment)
      const current = options.findIndex((o) => o.id === ex.id)
      const next = options[(current + 1) % options.length]
      if (next) setSwaps((s) => ({ ...s, [step]: next }))
      else setError('No other exercise for this area with your equipment')
    } catch (err) {
      setError((err as Error).message)
    }
  }

  async function finish() {
    setBusy(true)
    try { await api.finishWorkout(sessionId) } catch { /* the sets are already saved */ }
    setBusy(false)
    onFinish()
  }

  const target = timed
    ? `${ex.sets} × ${ex.durationSec ?? 30} s`
    : `${ex.sets} sets × ${ex.repsLow}–${ex.repsHigh} reps`

  return (
    <section className="card runner">
      <div className="runner-top">
        <span className="pill">{ex.region}</span>
        <span className="muted">{step + 1} / {plan.length}</span>
      </div>
      <h2>{ex.name}</h2>
      <p className="muted small">{EQUIPMENT[ex.equipment]}{ex.machine ? ` · ${ex.machine}` : ''} · {target} · rest {ex.restSec} s</p>

      <div className="feel"><span aria-hidden>◎</span><span><strong>Feel it: </strong>{ex.feel}</span></div>
      <ol className="cues">{ex.cues.map((c) => <li key={c}>{c}</li>)}</ol>
      {ex.wrongPlace && <p className="wrong small">{ex.wrongPlace}</p>}

      {hint && <p className="hint">{hint.message}</p>}
      {lastTime.length > 0 && (
        <p className="muted small">
          Last time: {lastTime.map((s) => (s.durationSec ? `${s.durationSec} s` : `${s.reps} × ${fromKg(s.weightKg, unit) ?? 0} ${u}`)).join(', ')}
        </p>
      )}

      <button type="button" className="btn ghost small" onClick={swap}>⇄ Swap exercise</button>

      <form className="set-form" onSubmit={logSet}>
        {timed ? (
          <label className="field"><span>Seconds</span>
            <input inputMode="numeric" value={seconds} onChange={(e) => setSeconds(e.target.value)} /></label>
        ) : (
          <>
            <label className="field"><span>Reps</span>
              <input inputMode="numeric" value={reps} onChange={(e) => setReps(e.target.value)} /></label>
            <label className="field"><span>Weight ({u})</span>
              <input inputMode="decimal" value={weight} onChange={(e) => setWeight(e.target.value)} /></label>
          </>
        )}
        <button type="submit" className="btn">Log set</button>
      </form>
      {error && <p className="warn small">{error}</p>}
      {setsForEx.length > 0 && (
        <ul className="sets">
          {setsForEx.map((s, i) => (
            <li key={s.id}>Set {i + 1}: {s.durationSec ? `${s.durationSec} s` : `${s.reps} × ${fromKg(s.weightKg, unit) ?? 0} ${u}`}</li>
          ))}
        </ul>
      )}

      <div className="runner-nav">
        <button type="button" className="btn ghost" disabled={step === 0} onClick={() => setStep(step - 1)}>Back</button>
        {last
          ? <button type="button" className="btn primary" disabled={busy} onClick={finish}>Finish workout</button>
          : <button type="button" className="btn primary" onClick={() => setStep(step + 1)}>Next →</button>}
      </div>
    </section>
  )
}
