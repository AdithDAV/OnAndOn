import { useCallback, useEffect, useState } from 'react'
import { shrinkPhoto } from '../lib/image'
import { api, type Meal, type MealItem } from '../lib/api'
import { MealEditor } from '../components/MealEditor'

const MEAL_NAMES = ['Breakfast', 'Lunch', 'Snack', 'Dinner']

export function Food({ date }: { date: string }) {
  const [meals, setMeals] = useState<Meal[]>([])
  const [name, setName] = useState('Breakfast')
  const [text, setText] = useState('')
  const [photoUrl, setPhotoUrl] = useState<string | null>(null)
  const [items, setItems] = useState<MealItem[] | null>(null)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [note, setNote] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const load = useCallback(() => api.meals(date).then(setMeals).catch((e) => setNote(e.message)), [date])
  useEffect(() => { load() }, [load])

  async function onPhoto(file: File | undefined) {
    if (!file) return
    setPhotoUrl(URL.createObjectURL(file))
    setBusy(true)
    setNote(null)
    try {
      // Anything already typed (a restaurant, brand or weight) goes with the photo as a hint.
      const res = await api.estimatePhoto(await shrinkPhoto(file), text)
      if (res.configured && res.ingredients) {
        setText(res.ingredients)
        setItems(res.items)
        setNote(res.message)
      } else {
        setNote(res.message)
      }
    } catch (e) {
      setNote((e as Error).message)
    } finally {
      setBusy(false)
    }
  }

  async function estimate() {
    if (!text.trim()) return
    setBusy(true)
    try {
      setItems(await api.estimate(text))
      setNote(null)
    } catch (e) {
      setNote((e as Error).message)
    } finally {
      setBusy(false)
    }
  }

  async function save() {
    if (!items?.length) return
    const clean = items.filter((i) => i.name.trim())
    if (editingId) await api.updateMeal(editingId, date, name, clean)
    else await api.saveMeal(date, name, clean)
    reset()
    load()
  }

  function reset() {
    setItems(null)
    setText('')
    setPhotoUrl(null)
    setEditingId(null)
    setNote(null)
  }

  function edit(m: Meal) {
    setEditingId(m.id)
    setName(m.name)
    setItems(m.items)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  return (
    <>
      <section className="card">
        <h3>{editingId ? 'Edit meal' : 'Log food'}</h3>
        <div className="chips">
          {MEAL_NAMES.map((n) => (
            <button key={n} type="button" className={`chip ${name === n ? 'on' : ''}`} aria-pressed={name === n}
              onClick={() => setName(n)}>{n}</button>
          ))}
        </div>

        {items == null && (
          <>
            <label className="photo-btn btn ghost wide">
              📷 Photo of the plate
              <input type="file" accept="image/*" capture="environment" hidden onChange={(e) => onPhoto(e.target.files?.[0])} />
            </label>
            {photoUrl && <img className="photo" src={photoUrl} alt="Meal" />}
            <label className="field">
              <span>Ingredients with grams, one per line</span>
              <textarea rows={5} value={text} onChange={(e) => setText(e.target.value)}
                placeholder={'200g chicken breast\n250g white rice\n2 eggs\nprotein bar: 200-250 kcal'} />
            </label>
            <button type="button" className="btn primary wide" disabled={busy || !text.trim()} onClick={estimate}>
              {busy ? 'Working…' : 'Break it down'}
            </button>
          </>
        )}

        {note && <p className="muted small">{note}</p>}

        {items != null && (
          <>
            <MealEditor items={items} onChange={setItems} />
            <div className="row">
              <button type="button" className="btn ghost" onClick={reset}>Cancel</button>
              <button type="button" className="btn primary" onClick={save}>Save {name.toLowerCase()}</button>
            </div>
          </>
        )}
      </section>

      {meals.length > 0 && (
        <section className="card">
          <h3>Meals this day</h3>
          {meals.map((m) => (
            <div key={m.id} className="meal-row">
              <button type="button" className="link" onClick={() => edit(m)}>
                <strong>{m.name}</strong> <span className="muted">{m.calories.toLocaleString('en-US')} kcal</span>
              </button>
              <button type="button" className="icon-btn" aria-label={`Delete ${m.name}`}
                onClick={async () => { await api.deleteMeal(m.id); load() }}>✕</button>
            </div>
          ))}
        </section>
      )}
    </>
  )
}
