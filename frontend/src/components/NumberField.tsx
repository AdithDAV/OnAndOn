import { useEffect, useState } from 'react'
import { singleNumber } from '../lib/nutrition'

interface Props {
  label: string
  value: number | null
  onCommit: (n: number) => void
  className?: string
}

/** Text field with a decimal keypad; commits on blur. A typed range ("300-400") becomes the higher number. */
export function NumberField({ label, value, onCommit, className }: Props) {
  const [text, setText] = useState(value == null ? '' : String(value))
  useEffect(() => setText(value == null ? '' : String(value)), [value])
  return (
    <label className={`field ${className ?? ''}`}>
      <span>{label}</span>
      <input
       
        inputMode="decimal"
        value={text}
        onChange={(e) => setText(e.target.value)}
        onFocus={(e) => e.target.select()}
        onBlur={() => {
          const n = singleNumber(text)
          setText(String(n))
          if (n !== value) onCommit(n)
        }}
      />
    </label>
  )
}
