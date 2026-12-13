import type { DaySummary } from '../lib/api'

const fmt = (n: number | null | undefined) => (n == null ? '—' : Math.round(n).toLocaleString('en-US'))

export function SummaryCard({ summary: s }: { summary: DaySummary }) {
  const verdictText = s.verdict === 'GOOD' ? 'Good day' : s.verdict === 'BAD' ? 'Bad day' : 'Needs watch burn'
  const proteinPct = Math.min(100, (s.protein / s.proteinTarget) * 100)
  const fiberPct = Math.min(100, (s.fiber / s.fiberTarget) * 100)
  return (
    <section className="card summary" aria-label="End of day summary">
      <div className={`verdict verdict-${s.verdict.toLowerCase()}`}>
        <span className="verdict-dot" aria-hidden />
        <strong>{verdictText}</strong>
      </div>

      <div className="balance" data-testid="balance">
        <span className="big">{fmt(s.balanceAmount)}</span>
        <span className="muted"> kcal {s.balanceType ? s.balanceType.toLowerCase() : ''}</span>
      </div>

      <dl className="stats">
        <div><dt>Eaten</dt><dd data-testid="eaten">{fmt(s.caloriesEaten)}</dd></div>
        <div><dt>Total burned</dt><dd data-testid="total-burned">{fmt(s.totalBurned)}</dd></div>
        <div><dt>Adjusted burn</dt><dd data-testid="adjusted-burn">{fmt(s.adjustedBurn)}</dd></div>
        <div><dt>Active</dt><dd data-testid="active">{fmt(s.activeCalories)}</dd></div>
      </dl>

      <div className="meter">
        <div className="meter-label"><span>Protein</span><span data-testid="protein">{fmt(s.protein)} / {fmt(s.proteinTarget)} g</span></div>
        <div className="meter-track"><div className="meter-fill protein" style={{ width: `${proteinPct}%` }} /></div>
      </div>
      <div className="meter">
        <div className="meter-label"><span>Fiber</span><span data-testid="fiber">{fmt(s.fiber)} / {fmt(s.fiberTarget)} g</span></div>
        <div className="meter-track"><div className="meter-fill fiber" style={{ width: `${fiberPct}%` }} /></div>
      </div>

      <ul className="reasons">
        {s.reasons.map((r) => <li key={r}>{r}</li>)}
      </ul>
      {s.workoutSets > 0 && <p className="muted small">{s.workoutSets} working sets logged</p>}
    </section>
  )
}
