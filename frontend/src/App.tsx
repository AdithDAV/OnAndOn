import { useEffect, useState } from 'react'
import { Today } from './pages/Today'
import { Gym } from './pages/Gym'
import { Food } from './pages/Food'
import { Settings } from './pages/Settings'
import { DatePicker } from './components/DatePicker'
import { todayISO } from './lib/date'

type Tab = 'today' | 'gym' | 'food' | 'settings'
const TABS: { id: Tab; label: string; icon: string }[] = [
  { id: 'today', label: 'Today', icon: '◐' },
  { id: 'gym', label: 'Gym', icon: '⛁' },
  { id: 'food', label: 'Food', icon: '◍' },
  { id: 'settings', label: 'Settings', icon: '⚙' },
]

const tabFromHash = (): Tab => {
  const h = window.location.hash.replace('#', '') as Tab
  return TABS.some((t) => t.id === h) ? h : 'today'
}

export default function App() {
  const [tab, setTab] = useState<Tab>(tabFromHash)
  const [date, setDate] = useState(todayISO())

  useEffect(() => {
    const onHash = () => setTab(tabFromHash())
    window.addEventListener('hashchange', onHash)
    return () => window.removeEventListener('hashchange', onHash)
  }, [])

  return (
    <div className="app">
      <header className="top">
        <h1>OnAndOn</h1>
        {tab !== 'settings' && <DatePicker date={date} onChange={setDate} />}
      </header>
      <main>
        {tab === 'today' && <Today date={date} />}
        {tab === 'gym' && <Gym date={date} />}
        {tab === 'food' && <Food date={date} />}
        {tab === 'settings' && <Settings />}
      </main>
      <nav className="tabs" aria-label="Sections">
        {TABS.map((t) => (
          <a key={t.id} href={`#${t.id}`} className={tab === t.id ? 'active' : ''} aria-current={tab === t.id ? 'page' : undefined}>
            <span aria-hidden>{t.icon}</span>{t.label}
          </a>
        ))}
      </nav>
    </div>
  )
}
