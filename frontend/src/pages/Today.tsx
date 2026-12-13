import { useCallback, useEffect, useState } from 'react'
import { api, type DaySummary } from '../lib/api'
import { SummaryCard } from '../components/SummaryCard'
import { NumberField } from '../components/NumberField'

export function Today({ date }: { date: string }) {
  const [summary, setSummary] = useState<DaySummary | null>(null)
  const [total, setTotal] = useState<number | null>(null)
  const [active, setActive] = useState<number | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [saved, setSaved] = useState(false)

  const load = useCallback(async () => {
    setError(null)
    try {
      setSummary(await api.summary(date))
      const burn = await api.burn(date).catch(() => null)
      setTotal(burn?.totalBurn ?? null)
      setActive(burn?.activeBurn ?? null)
    } catch (e) {
      setError((e as Error).message)
    }
  }, [date])

  useEffect(() => { load() }, [load])

  async function saveBurn(e: React.FormEvent) {
    e.preventDefault()
    if (total == null || active == null) { setError('Enter both numbers from the watch'); return }
    try {
      await api.setBurn(date, total, active)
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
      <form className="card burn" onSubmit={saveBurn}>
        <h3>Apple Watch burn</h3>
        <p className="muted small">From the Activity app: Total calories and Active calories.</p>
        <div className="row">
          <NumberField label="Total kcal" value={total} onCommit={setTotal} />
          <NumberField label="Active kcal" value={active} onCommit={setActive} />
        </div>
        <button className="btn primary" type="submit">{saved ? 'Saved ✓' : 'Save burn'}</button>
      </form>
      {error && <p className="warn">{error}</p>}
    </>
  )
}
