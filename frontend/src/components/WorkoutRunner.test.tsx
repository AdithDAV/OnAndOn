import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { WorkoutRunner } from './WorkoutRunner'
import { exercise, plan } from '../test/fixtures'
import { api } from '../lib/api'

vi.mock('../lib/api', () => ({ api: { logSet: vi.fn(), alternatives: vi.fn(), finishWorkout: vi.fn() } }))

const props = { sessionId: 7, plan, unit: 'LB' as const, equipment: [], onFinish: () => {} }

describe('WorkoutRunner', () => {
  beforeEach(() => {
    vi.mocked(api.logSet).mockImplementation(async (_id, exerciseId, reps, weight) =>
      ({ id: 99, exerciseId, exerciseName: 'x', setNumber: 1, reps, weightKg: weight == null ? null : weight / 2.20462, durationSec: null, loggedAt: '' }))
    vi.mocked(api.alternatives).mockResolvedValue([exercise('incline-smith-press', 'Incline Smith Press')])
    vi.mocked(api.finishWorkout).mockResolvedValue({} as never)
  })

  it('shows one exercise at a time with cues, where to feel it and what to fix', () => {
    render(<WorkoutRunner {...props} />)
    expect(screen.getByRole('heading', { name: 'Incline Dumbbell Press' })).toBeInTheDocument()
    expect(screen.getByText('Incline Dumbbell Press cue')).toBeInTheDocument()
    expect(screen.getByText('Incline Dumbbell Press feel')).toBeInTheDocument()
    expect(screen.getByText('Incline Dumbbell Press wrong place')).toBeInTheDocument()
    expect(screen.queryByText('Flat Dumbbell Bench Press')).not.toBeInTheDocument()
    expect(screen.getByText('1 / 2')).toBeInTheDocument()
  })

  it('shows the target, the overload hint and last time in the profile unit', () => {
    render(<WorkoutRunner {...props} />)
    expect(screen.getByText(/3 sets × 8–12 reps/)).toBeInTheDocument()
    expect(screen.getByText('Go for 10 reps at 50 lb')).toBeInTheDocument()
    expect(screen.getByText(/last time: 9 × 50 lb/i)).toBeInTheDocument()
  })

  it('logs sets with reps and weight', async () => {
    render(<WorkoutRunner {...props} />)
    await userEvent.type(screen.getByLabelText('Reps'), '10')
    await userEvent.type(screen.getByLabelText('Weight (lb)'), '50')
    await userEvent.click(screen.getByRole('button', { name: /log set/i }))
    expect(api.logSet).toHaveBeenCalledWith(7, 'incline-db-press', 10, 50, null)
    expect(await screen.findByText(/set 1: 10 × 50 lb/i)).toBeInTheDocument()
  })

  it('moves to the next exercise and finishes the session after the last', async () => {
    const onFinish = vi.fn()
    render(<WorkoutRunner {...props} onFinish={onFinish} />)
    await userEvent.click(screen.getByRole('button', { name: /next/i }))
    expect(screen.getByRole('heading', { name: 'Flat Dumbbell Bench Press' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: /finish/i }))
    expect(api.finishWorkout).toHaveBeenCalledWith(7)
    expect(onFinish).toHaveBeenCalled()
  })

  it('swaps to an alternative for the same region', async () => {
    render(<WorkoutRunner {...props} />)
    await userEvent.click(screen.getByRole('button', { name: /swap/i }))
    expect(await screen.findByRole('heading', { name: 'Incline Smith Press' })).toBeInTheDocument()
  })
})
