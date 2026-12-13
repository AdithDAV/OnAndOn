import { useEffect, useState } from 'react'
import { api, TOKEN_KEY, type Profile } from '../lib/api'
import { NumberField } from '../components/NumberField'

/** Targets and units only. Body stats stay in the gitignored personal-seed.json on the server. */
export function Settings() {
  const [profile, setProfile] = useState<Profile | null>(null)
  const [token, setToken] = useState(localStorage.getItem(TOKEN_KEY) ?? '')
  const [msg, setMsg] = useState<string | null>(null)

  useEffect(() => { api.profile().then(setProfile).catch((e) => setMsg(e.message)) }, [])

  function saveToken() {
    if (token.trim()) localStorage.setItem(TOKEN_KEY, token.trim())
    else localStorage.removeItem(TOKEN_KEY)
    setMsg('Access token saved on this phone')
    api.profile().then(setProfile).catch((e) => setMsg(e.message))
  }

  async function saveProfile() {
    if (!profile) return
    try {
      setProfile(await api.saveProfile(profile))
      setMsg('Targets saved')
    } catch (e) {
      setMsg((e as Error).message)
    }
  }

  const set = (patch: Partial<Profile>) => profile && setProfile({ ...profile, ...patch })

  return (
    <>
      <section className="card settings">
        <h3>Server access</h3>
        <label className="field"><span>Access token</span>
          <input type="password" autoComplete="off" value={token} onChange={(e) => setToken(e.target.value)} /></label>
        <button type="button" className="btn" onClick={saveToken}>Save token</button>
      </section>

      {profile && (
        <section className="card settings">
          <h3>Daily targets</h3>
          <div className="row">
            <NumberField label="Calories" value={profile.dailyCalorieTarget} onCommit={(v) => set({ dailyCalorieTarget: v })} />
            <NumberField label="Protein g" value={profile.proteinTargetG} onCommit={(v) => set({ proteinTargetG: v })} />
          </div>
          <div className="row">
            <NumberField label="Fiber g" value={profile.fiberTargetG} onCommit={(v) => set({ fiberTargetG: v })} />
            <NumberField label="Added sugar max g" value={profile.addedSugarLimitG} onCommit={(v) => set({ addedSugarLimitG: v })} />
          </div>
          <NumberField label="Share of watch active calories to count (0–1)" value={profile.activeBurnFactor}
            onCommit={(v) => set({ activeBurnFactor: Math.min(1, v) })} />
          <h3>Weights in</h3>
          <div className="chips">
            {(['LB', 'KG'] as const).map((u) => (
              <button key={u} type="button" className={`chip ${profile.weightUnit === u ? 'on' : ''}`} aria-pressed={profile.weightUnit === u}
                onClick={() => set({ weightUnit: u })}>{u.toLowerCase()}</button>
            ))}
          </div>
          <button type="button" className="btn primary" onClick={saveProfile}>Save targets</button>
        </section>
      )}
      {msg && <p className="muted">{msg}</p>}
    </>
  )
}
