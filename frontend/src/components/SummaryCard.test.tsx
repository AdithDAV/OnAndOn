import { describe, expect, it } from 'vitest'
import { render, screen } from '@testing-library/react'
import { SummaryCard } from './SummaryCard'
import { goodDay, pendingDay } from '../test/fixtures'

describe('SummaryCard', () => {
  it('shows the end-of-day numbers and a verdict', () => {
    render(<SummaryCard summary={goodDay} />)
    expect(screen.getByText('Good day')).toBeInTheDocument()
    expect(screen.getByTestId('eaten')).toHaveTextContent('2,411')
    expect(screen.getByTestId('protein')).toHaveTextContent('193')
    expect(screen.getByTestId('fiber')).toHaveTextContent('33')
    expect(screen.getByTestId('total-burned')).toHaveTextContent('3,100')
    expect(screen.getByTestId('adjusted-burn')).toHaveTextContent('2,888')
    expect(screen.getByTestId('active')).toHaveTextContent('850')
    expect(screen.getByTestId('balance')).toHaveTextContent('477')
    expect(screen.getByTestId('balance')).toHaveTextContent(/deficit/i)
  })

  it('says it needs the watch numbers before judging the day', () => {
    render(<SummaryCard summary={pendingDay} />)
    expect(screen.getByText(/needs watch burn/i)).toBeInTheDocument()
    expect(screen.getByTestId('balance')).toHaveTextContent('—')
  })

  it('shows a bad day for a surplus', () => {
    render(<SummaryCard summary={{ ...goodDay, verdict: 'BAD', balance: 600, balanceType: 'SURPLUS', balanceAmount: 600 }} />)
    expect(screen.getByText('Bad day')).toBeInTheDocument()
    expect(screen.getByTestId('balance')).toHaveTextContent(/surplus/i)
  })
})
