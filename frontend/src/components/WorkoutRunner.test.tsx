import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { WorkoutRunner } from './WorkoutRunner'
import { plan } from '../test/fixtures'
import { api } from '../lib/api'

vi.mock('../lib/api', () => ({ api: { logSet: vi.fn() } }))

describe('WorkoutRunner', () => {
  beforeEach(() => {
    vi.mocked(api.logSet).mockImplementation(async (_id, exerciseId, reps, weight, unit) =>
      ({ exerciseId, exerciseName: 'x', setNumber: 1, reps, weight, unit }))
  })

  it('shows one exercise at a time with form cues and where to feel it', () => {
    render(<WorkoutRunner sessionId={1} plan={plan} onFinish={() => {}} />)
    expect(screen.getByRole('heading', { name: 'Incline Dumbbell Press' })).toBeInTheDocument()
    expect(screen.getByText('Incline Dumbbell Press cue')).toBeInTheDocument()
    expect(screen.getByText('Incline Dumbbell Press feel')).toBeInTheDocument()
    expect(screen.queryByText('Flat Dumbbell Press')).not.toBeInTheDocument()
    expect(screen.getByText('1 / 2')).toBeInTheDocument()
  })

  it('logs sets with reps and weight', async () => {
    render(<WorkoutRunner sessionId={7} plan={plan} onFinish={() => {}} />)
    await userEvent.type(screen.getByLabelText('Reps'), '10')
    await userEvent.type(screen.getByLabelText('Weight'), '24')
    await userEvent.click(screen.getByRole('button', { name: /log set/i }))
    expect(api.logSet).toHaveBeenCalledWith(7, 'incline-db-press', 10, 24, 'kg')
    expect(await screen.findByText(/set 1: 10 × 24 kg/i)).toBeInTheDocument()
  })

  it('moves to the next exercise and finishes after the last', async () => {
    const onFinish = vi.fn()
    render(<WorkoutRunner sessionId={1} plan={plan} onFinish={onFinish} />)
    await userEvent.click(screen.getByRole('button', { name: /next/i }))
    expect(screen.getByRole('heading', { name: 'Flat Dumbbell Press' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: /finish/i }))
    expect(onFinish).toHaveBeenCalled()
  })

  it('swaps to an alternative for the same region', async () => {
    render(<WorkoutRunner sessionId={1} plan={plan} onFinish={() => {}} />)
    await userEvent.click(screen.getByRole('button', { name: /swap/i }))
    expect(screen.getByRole('heading', { name: 'Incline Smith Press' })).toBeInTheDocument()
  })
})
