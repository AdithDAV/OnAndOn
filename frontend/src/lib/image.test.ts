import { describe, expect, it } from 'vitest'
import { shrinkPhoto } from './image'

describe('shrinkPhoto', () => {
  it('keeps the original photo when the browser cannot decode it', async () => {
    const photo = new File(['not really a picture'], 'plate.heic', { type: 'image/heic' })
    expect(await shrinkPhoto(photo)).toBe(photo)
  })
})
