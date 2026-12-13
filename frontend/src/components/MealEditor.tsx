import type { MealItem } from '../lib/api'
import { blankItem, NUTRIENTS, scaleToGrams, totals } from '../lib/nutrition'
import { NumberField } from './NumberField'

interface Props {
  items: MealItem[]
  onChange: (items: MealItem[]) => void
}

export function MealEditor({ items, onChange }: Props) {
  const set = (i: number, next: MealItem) => onChange(items.map((it, j) => (j === i ? next : it)))
  const t = totals(items)
  return (
    <div className="meal-editor">
      {items.map((it, i) => (
        <div className={`item ${it.recognized ? '' : 'unrecognized'}`} key={i} data-testid={`item-${i}`}>
          <div className="item-head">
            <input
              className="item-name"
              aria-label="Food"
              placeholder="Food name"
              value={it.name}
              onChange={(e) => set(i, { ...it, name: e.target.value })}
            />
            <NumberField label="Grams" className="grams" value={it.grams}
              onCommit={(g) => set(i, scaleToGrams(it, g))} />
            <button type="button" className="icon-btn" aria-label={`Remove ${it.name || 'item'}`}
              onClick={() => onChange(items.filter((_, j) => j !== i))}>✕</button>
          </div>
          {!it.recognized && <p className="warn small">Not recognised. Fill in the numbers yourself.</p>}
          {it.recognized && it.estimated && <p className="muted small">Estimate: the higher number was used</p>}
          <div className="nutrients">
            {NUTRIENTS.map((n) => (
              <NumberField key={n.key} label={n.label} value={it[n.key]}
                onCommit={(v) => set(i, { ...it, [n.key]: n.key === 'calories' ? Math.round(v) : v, recognized: true })} />
            ))}
          </div>
        </div>
      ))}
      <button type="button" className="btn ghost" onClick={() => onChange([...items, blankItem()])}>+ Add item</button>
      <div className="meal-total" data-testid="meal-total">
        <strong>{t.calories.toLocaleString('en-US')} kcal</strong>
        <span className="muted"> · P {t.protein} · C {t.carbs} · F {t.fat} · Fiber {t.fiber} · Added sugar {t.addedSugar}</span>
      </div>
    </div>
  )
}
