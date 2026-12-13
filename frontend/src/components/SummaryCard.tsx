import type { DailySummary } from '../lib/api'

const fmt = (n: number | null | undefined) => (n == null ? '—' : Math.round(n).toLocaleString('en-US'))
const VERDICT = { GOOD: 'Good day', BAD: 'Bad day', NO_DATA: 'Not enough data' } as const

/** End-of-day totals only: it never lists the foods eaten. */
export function SummaryCard({ summary: s }: { summary: DailySummary }) {
  const proteinPct = Math.min(100, (s.proteinG / Math.max(1, s.proteinTargetG)) * 100)
  const fiberPct = Math.min(100, (s.fiberG / Math.max(1, s.fiberTargetG)) * 100)
  const label = s.balanceLabel?.toLowerCase() ?? ''
  return (
    <section className="card summary" aria-label="End of day summary">
      <div className={`verdict verdict-${s.verdict.toLowerCase()}`}>
        <span className="verdict-dot" aria-hidden />
        <strong>{VERDICT[s.verdict]}</strong>
      </div>

      <div className="balance" data-testid="balance">
        <span className="big">{fmt(s.balance == null ? null : Math.abs(s.balance))}</span>
        <span className="muted"> kcal {label}</span>
      </div>
      {s.burnEstimated && <p className="muted small">Burn is estimated: add your watch numbers below.</p>}

      <dl className="stats">
        <div><dt>Eaten</dt><dd data-testid="eaten">{fmt(s.caloriesEaten)}</dd></div>
        <div><dt>Total burned</dt><dd data-testid="total-burned">{fmt(s.totalBurned)}</dd></div>
        <div><dt>Adjusted burn</dt><dd data-testid="adjusted-burn">{fmt(s.adjustedBurn)}</dd></div>
        <div><dt>Active</dt><dd data-testid="active">{fmt(s.activeCalories)}</dd></div>
      </dl>

      <div className="meter">
        <div className="meter-label"><span>Protein</span><span data-testid="protein">{fmt(s.proteinG)} / {fmt(s.proteinTargetG)} g</span></div>
        <div className="meter-track"><div className="meter-fill protein" style={{ width: `${proteinPct}%` }} /></div>
      </div>
      <div className="meter">
        <div className="meter-label"><span>Fiber</span><span data-testid="fiber">{fmt(s.fiberG)} / {fmt(s.fiberTargetG)} g</span></div>
        <div className="meter-track"><div className="meter-fill fiber" style={{ width: `${fiberPct}%` }} /></div>
      </div>

      <ul className="reasons">{s.reasons.map((r) => <li key={r}>{r}</li>)}</ul>
      <p className="muted small">Target {fmt(s.calorieTarget)} kcal{s.workoutsLogged > 0 ? ` · ${s.workoutsLogged} workout logged` : ''}</p>
    </section>
  )
}
