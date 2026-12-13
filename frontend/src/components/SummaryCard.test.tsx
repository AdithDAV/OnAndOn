import { describe, expect, it } from 'vitest'
import { render, screen } from '@testing-library/react'
import { SummaryCard } from './SummaryCard'
import { goodDay, noDataDay } from '../test/fixtures'

describe('SummaryCard', () => {
  it('shows every end-of-day number and the verdict', () => {
    render(<SummaryCard summary={goodDay} />)
    expect(screen.getByText('Good day')).toBeInTheDocument()
    expect(screen.getByTestId('eaten')).toHaveTextContent('1,750')
    expect(screen.getByTestId('protein')).toHaveTextContent('146 / 140 g')
    expect(screen.getByTestId('fiber')).toHaveTextContent('31 / 30 g')
    expect(screen.getByTestId('total-burned')).toHaveTextContent('2,900')
    expect(screen.getByTestId('adjusted-burn')).toHaveTextContent('2,760')
    expect(screen.getByTestId('active')).toHaveTextContent('700')
    expect(screen.getByTestId('balance')).toHaveTextContent('1,010')
    expect(screen.getByTestId('balance')).toHaveTextContent(/deficit/i)
  })

  it('shows a surplus and a bad day', () => {
    render(<SummaryCard summary={{ ...goodDay, verdict: 'BAD', balance: -400, balanceLabel: 'SURPLUS' }} />)
    expect(screen.getByText('Bad day')).toBeInTheDocument()
    expect(screen.getByTestId('balance')).toHaveTextContent('400')
    expect(screen.getByTestId('balance')).toHaveTextContent(/surplus/i)
  })

  it('says when there is not enough data and when burn is estimated', () => {
    render(<SummaryCard summary={noDataDay} />)
    expect(screen.getByText('Not enough data')).toBeInTheDocument()
    expect(screen.getByText(/estimated: add your watch numbers/i)).toBeInTheDocument()
    expect(screen.getByTestId('total-burned')).toHaveTextContent('—')
  })
})
