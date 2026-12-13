import { describe, expect, it, vi } from 'vitest'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { MealEditor } from './MealEditor'
import type { EditableItem } from '../lib/api'
import { item } from '../test/fixtures'

function Harness({ initial, onChange }: { initial: EditableItem[]; onChange?: (i: EditableItem[]) => void }) {
  const [items, setItems] = useState(initial)
  return <MealEditor items={items} onChange={(i) => { setItems(i); onChange?.(i) }} />
}

describe('MealEditor', () => {
  it('shows a per-item breakdown with every nutrient', () => {
    render(<Harness initial={[item({})]} />)
    const row = screen.getByTestId('item-0')
    expect(within(row).getByLabelText('kcal')).toHaveValue('330')
    expect(within(row).getByLabelText('Protein')).toHaveValue('62')
    expect(within(row).getByLabelText('Carbs')).toHaveValue('0')
    expect(within(row).getByLabelText('Fat')).toHaveValue('7.2')
    expect(within(row).getByLabelText('Fiber')).toHaveValue('0')
    expect(within(row).getByLabelText('Added sugar')).toHaveValue('0')
  })

  it('updates the total when a number is edited, keeping the higher number of a range', async () => {
    render(<Harness initial={[item({}), item({ name: 'rice', calories: 300 })]} />)
    expect(screen.getByTestId('meal-total')).toHaveTextContent('630')
    const kcal = within(screen.getByTestId('item-1')).getByLabelText('kcal')
    await userEvent.clear(kcal)
    await userEvent.type(kcal, '350-420')
    await userEvent.tab()
    expect(screen.getByTestId('meal-total')).toHaveTextContent('750')
  })

  it('rescales nutrients when grams change', async () => {
    render(<Harness initial={[item({})]} />)
    const grams = within(screen.getByTestId('item-0')).getByLabelText('Grams')
    await userEvent.clear(grams)
    await userEvent.type(grams, '100')
    await userEvent.tab()
    expect(within(screen.getByTestId('item-0')).getByLabelText('kcal')).toHaveValue('165')
  })

  it('flags foods it did not recognise', () => {
    render(<Harness initial={[item({ name: 'mystery stew', recognized: false, calories: 0 })]} />)
    expect(screen.getByText(/not recognised/i)).toBeInTheDocument()
  })

  it('can add and remove items', async () => {
    const onChange = vi.fn()
    render(<Harness initial={[item({})]} onChange={onChange} />)
    await userEvent.click(screen.getByRole('button', { name: /add item/i }))
    expect(onChange.mock.lastCall![0]).toHaveLength(2)
    await userEvent.click(screen.getAllByRole('button', { name: /remove/i })[0])
    expect(onChange.mock.lastCall![0]).toHaveLength(1)
  })
})
