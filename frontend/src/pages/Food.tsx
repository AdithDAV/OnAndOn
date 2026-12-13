import { useCallback, useEffect, useState } from 'react'
import { api, ApiError, toFoodItem, type EditableItem, type FoodEntry, type MealType } from '../lib/api'
import { MealEditor } from '../components/MealEditor'
import { estimateIngredients } from '../lib/ingredients'
import { asEditable } from '../lib/nutrition'

const MEALS: { id: MealType; label: string }[] = [
  { id: 'BREAKFAST', label: 'Breakfast' }, { id: 'LUNCH', label: 'Lunch' }, { id: 'SNACK', label: 'Snack' },
  { id: 'DINNER', label: 'Dinner' }, { id: 'DRINK', label: 'Drink' },
]
const labelOf = (m: MealType) => MEALS.find((x) => x.id === m)!.label

function readAsBase64(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(String(reader.result).split(',')[1] ?? '')
    reader.onerror = () => reject(reader.error)
    reader.readAsDataURL(file)
  })
}

export function Food({ date }: { date: string }) {
  const [entries, setEntries] = useState<FoodEntry[]>([])
  const [mealType, setMealType] = useState<MealType>('BREAKFAST')
  const [name, setName] = useState('')
  const [text, setText] = useState('')
  const [photoUrl, setPhotoUrl] = useState<string | null>(null)
  const [fromPhoto, setFromPhoto] = useState(false)
  const [items, setItems] = useState<EditableItem[] | null>(null)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [note, setNote] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const load = useCallback(() => api.food(date).then(setEntries).catch((e) => setNote(e.message)), [date])
  useEffect(() => { load() }, [load])

  async function onPhoto(file: File | undefined) {
    if (!file) return
    setPhotoUrl(URL.createObjectURL(file))
    setBusy(true)
    setNote(null)
    try {
      const est = await api.estimatePhoto(await readAsBase64(file), file.type || 'image/jpeg', text || undefined)
      setItems(est.items.map(asEditable))
      setName(est.mealName)
      setFromPhoto(true)
      if (est.notes) setNote(est.notes)
    } catch (e) {
      setNote(e instanceof ApiError && e.status === 503
        ? 'Photo estimates are not set up on the server yet. Type what is on the plate with grams below.'
        : (e as Error).message)
    } finally {
      setBusy(false)
    }
  }

  function breakDown() {
    const result = estimateIngredients(text)
    setItems(result)
    setNote(result.some((i) => !i.recognized) ? 'Some foods were not recognised: fill those in.' : null)
  }

  async function save() {
    if (!items) return
    const clean = items.filter((i) => i.name.trim()).map(toFoodItem)
    if (clean.length === 0) { setNote('Add at least one food'); return }
    const entry = {
      date, mealType, name: name.trim() || labelOf(mealType), items: clean,
      source: fromPhoto ? 'PHOTO' as const : 'MANUAL' as const, notes: null,
    }
    try {
      if (editingId) await api.updateFood(editingId, entry)
      else await api.saveFood(entry)
      reset()
      load()
    } catch (e) {
      setNote((e as Error).message)
    }
  }

  function reset() {
    setItems(null); setText(''); setName(''); setPhotoUrl(null); setFromPhoto(false); setEditingId(null); setNote(null)
  }

  function edit(e: FoodEntry) {
    setEditingId(e.id); setMealType(e.mealType); setName(e.name); setItems(e.items.map(asEditable)); setFromPhoto(e.source === 'PHOTO')
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  return (
    <>
      <section className="card">
        <h3>{editingId ? 'Edit meal' : 'Log food'}</h3>
        <div className="chips">
          {MEALS.map((m) => (
            <button key={m.id} type="button" className={`chip ${mealType === m.id ? 'on' : ''}`} aria-pressed={mealType === m.id}
              onClick={() => setMealType(m.id)}>{m.label}</button>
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
            <button type="button" className="btn primary wide" disabled={busy || !text.trim()} onClick={breakDown}>
              {busy ? 'Working…' : 'Break it down'}
            </button>
          </>
        )}

        {note && <p className="muted small">{note}</p>}

        {items != null && (
          <>
            <label className="field"><span>Meal name</span>
              <input value={name} placeholder={labelOf(mealType)} onChange={(e) => setName(e.target.value)} /></label>
            <MealEditor items={items} onChange={setItems} />
            <div className="row">
              <button type="button" className="btn ghost" onClick={reset}>Cancel</button>
              <button type="button" className="btn primary" onClick={save}>Save</button>
            </div>
          </>
        )}
      </section>

      {entries.length > 0 && (
        <section className="card">
          <h3>Meals this day</h3>
          {entries.map((e) => (
            <div key={e.id} className="meal-row">
              <button type="button" className="link" onClick={() => edit(e)}>
                <strong>{e.name}</strong> <span className="muted">{labelOf(e.mealType)} · {e.calories.toLocaleString('en-US')} kcal</span>
              </button>
              <button type="button" className="icon-btn" aria-label={`Delete ${e.name}`}
                onClick={async () => { await api.deleteFood(e.id); load() }}>✕</button>
            </div>
          ))}
        </section>
      )}
    </>
  )
}
