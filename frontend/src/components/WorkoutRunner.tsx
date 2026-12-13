import { useState } from 'react'
import { api, type Exercise, type LoggedSet, type Suggestion, type Unit } from '../lib/api'

interface Props {
  sessionId: number
  plan: Suggestion[]
  onFinish: () => void
}

const EQUIPMENT_LABEL: Record<string, string> = {
  BARBELL: 'Barbell', DUMBBELL: 'Dumbbells', CABLE: 'Cable', MACHINE: 'Machine', SMITH: 'Smith machine', BODYWEIGHT: 'Bodyweight',
}

export function WorkoutRunner({ sessionId, plan, onFinish }: Props) {
  const [step, setStep] = useState(0)
  const [choice, setChoice] = useState<number[]>(() => plan.map(() => 0))
  const [logged, setLogged] = useState<LoggedSet[]>([])
  const [reps, setReps] = useState('')
  const [weight, setWeight] = useState('')
  const [unit, setUnit] = useState<Unit>(() => (localStorage.getItem('unit') as Unit) ?? 'kg')
  const [error, setError] = useState<string | null>(null)

  const s = plan[step]
  const options: Exercise[] = [s.exercise, ...s.alternatives]
  const ex = options[choice[step] % options.length]
  const setsForEx = logged.filter((l) => l.exerciseId === ex.id)
  const last = step === plan.length - 1

  async function logSet(e: React.FormEvent) {
    e.preventDefault()
    const r = parseInt(reps, 10)
    const w = parseFloat(weight || '0')
    if (!r || r < 1) { setError('Enter reps'); return }
    setError(null)
    try {
      const set = await api.logSet(sessionId, ex.id, r, w, unit)
      setLogged((l) => [...l, { ...set, setNumber: setsForEx.length + 1 }])
    } catch (err) {
      setError((err as Error).message)
    }
  }

  function toggleUnit() {
    const next = unit === 'kg' ? 'lb' : 'kg'
    localStorage.setItem('unit', next)
    setUnit(next)
  }

  return (
    <section className="card runner">
      <div className="runner-top">
        <span className="pill">{s.region}</span>
        <span className="muted">{step + 1} / {plan.length}</span>
      </div>
      <h2>{ex.name}</h2>
      <p className="muted small">{EQUIPMENT_LABEL[ex.equipment]}{ex.machine ? ` · ${ex.machine}` : ''}</p>

      <div className="feel"><span aria-hidden>◎</span> <span><strong>Feel it: </strong>{ex.feelIt}</span></div>
      <ol className="cues">
        {ex.cues.map((c) => <li key={c}>{c}</li>)}
      </ol>
      {options.length > 1 && (
        <button type="button" className="btn ghost small"
          onClick={() => setChoice((cs) => cs.map((c, i) => (i === step ? c + 1 : c)))}>
          ⇄ Swap exercise ({options.length - 1} more)
        </button>
      )}

      <form className="set-form" onSubmit={logSet}>
        <label className="field"><span>Reps</span>
          <input inputMode="numeric" value={reps} onChange={(e) => setReps(e.target.value)} /></label>
        <label className="field"><span>Weight</span>
          <input inputMode="decimal" value={weight} onChange={(e) => setWeight(e.target.value)} /></label>
        <button type="button" className="btn ghost unit" onClick={toggleUnit} aria-label="Toggle unit">{unit}</button>
        <button type="submit" className="btn">Log set</button>
      </form>
      {error && <p className="warn small">{error}</p>}
      {setsForEx.length > 0 && (
        <ul className="sets">
          {setsForEx.map((l, i) => <li key={i}>Set {i + 1}: {l.reps} × {l.weight} {l.unit}</li>)}
        </ul>
      )}

      <div className="runner-nav">
        <button type="button" className="btn ghost" disabled={step === 0} onClick={() => setStep(step - 1)}>Back</button>
        {last
          ? <button type="button" className="btn primary" onClick={onFinish}>Finish workout</button>
          : <button type="button" className="btn primary" onClick={() => setStep(step + 1)}>Next →</button>}
      </div>
    </section>
  )
}
