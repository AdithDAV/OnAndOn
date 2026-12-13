import { useCallback, useEffect, useState } from 'react'
import { api, type DailySummary } from '../lib/api'
import { SummaryCard } from '../components/SummaryCard'
import { NumberField } from '../components/NumberField'

export function Today({ date }: { date: string }) {
  const [summary, setSummary] = useState<DailySummary | null>(null)
  const [total, setTotal] = useState<number | null>(null)
  const [active, setActive] = useState<number | null>(null)
  const [steps, setSteps] = useState<number | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [saved, setSaved] = useState(false)

  const load = useCallback(async () => {
    setError(null)
    try {
      const [s, a] = await Promise.all([api.summary(date), api.activity(date)])
      setSummary(s)
      setTotal(a.totalBurned)
      setActive(a.activeCalories)
      setSteps(a.steps)
    } catch (e) {
      setError((e as Error).message)
    }
  }, [date])

  useEffect(() => { load() }, [load])

  async function save(e: React.FormEvent) {
    e.preventDefault()
    if (total != null && active != null && active > total) { setError('Active calories cannot be more than total'); return }
    try {
      await api.saveActivity(date, total, active, steps, null)
      setSaved(true)
      setTimeout(() => setSaved(false), 1500)
      await load()
    } catch (err) {
      setError((err as Error).message)
    }
  }

  return (
    <>
      {summary && <SummaryCard summary={summary} />}
      <form className="card burn" onSubmit={save}>
        <h3>Apple Watch</h3>
        <p className="muted small">From the Activity app: Total and Active calories.</p>
        <div className="row">
          <NumberField label="Total kcal" value={total} onCommit={setTotal} />
          <NumberField label="Active kcal" value={active} onCommit={setActive} />
          <NumberField label="Steps" value={steps} onCommit={setSteps} />
        </div>
        <button className="btn primary" type="submit">{saved ? 'Saved ✓' : 'Save'}</button>
      </form>
      {error && <p className="warn">{error}</p>}
    </>
  )
}
