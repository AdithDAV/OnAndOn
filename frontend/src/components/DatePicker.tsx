import { prettyDate, shiftDay, todayISO } from '../lib/date'

export function DatePicker({ date, onChange }: { date: string; onChange: (d: string) => void }) {
  return (
    <div className="date-picker">
      <button type="button" className="icon-btn" aria-label="Previous day" onClick={() => onChange(shiftDay(date, -1))}>‹</button>
      <label>
        <span className="date-label">{prettyDate(date)}</span>
        <input type="date" aria-label="Date" value={date} max={todayISO()} onChange={(e) => e.target.value && onChange(e.target.value)} />
      </label>
      <button type="button" className="icon-btn" aria-label="Next day" disabled={date >= todayISO()}
        onClick={() => onChange(shiftDay(date, 1))}>›</button>
    </div>
  )
}
