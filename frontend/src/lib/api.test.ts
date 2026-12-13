import { afterEach, describe, expect, it, vi } from 'vitest'
import { api, apiUrl } from './api'

afterEach(() => vi.unstubAllGlobals())

describe('api.estimatePhoto', () => {
  it('sends the photo with what was typed next to it', async () => {
    const fetchMock = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({ configured: true, ingredients: '150g Rice', items: [], message: null }), { status: 200 }),
    )
    vi.stubGlobal('fetch', fetchMock)

    await api.estimatePhoto(new File(['x'], 'plate.jpg', { type: 'image/jpeg' }), '  Cava bowl  ')

    const [url, init] = fetchMock.mock.calls[0]
    expect(url).toMatch(/\/api\/meals\/estimate-photo$/)
    const form = init.body as FormData
    expect(form.get('hint')).toBe('Cava bowl')
    expect((form.get('photo') as File).name).toBe('plate.jpg')
  })

  it('leaves the hint out when nothing was typed', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response(JSON.stringify({ configured: false, ingredients: null, items: [], message: 'off' })))
    vi.stubGlobal('fetch', fetchMock)

    await api.estimatePhoto(new File(['x'], 'plate.jpg', { type: 'image/jpeg' }), '')

    expect((fetchMock.mock.calls[0][1].body as FormData).has('hint')).toBe(false)
  })
})

describe('apiUrl', () => {
  it('does not double the slash when the server address ends in one', () => {
    expect(apiUrl('https://onandon.onrender.com/', '/api/splits')).toBe('https://onandon.onrender.com/api/splits')
    expect(apiUrl('https://onandon.onrender.com', '/api/splits')).toBe('https://onandon.onrender.com/api/splits')
    expect(apiUrl('', '/api/splits')).toBe('/api/splits')
  })
})
