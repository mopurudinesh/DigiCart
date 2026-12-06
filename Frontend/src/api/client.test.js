import { afterEach, describe, expect, it, vi } from 'vitest'
import { apiClient } from './client.js'

describe('apiClient CSRF handling', () => {
  afterEach(() => vi.unstubAllGlobals())

  it('fetches a fresh CSRF token before each write request', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        headers: { get: () => 'application/json' },
        json: async () => ({ token: 'fresh-csrf-token' }),
      })
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        headers: { get: () => 'application/json' },
        json: async () => ({ itemCount: 1 }),
      })
    vi.stubGlobal('fetch', fetchMock)

    await apiClient.request('/cart/add', { method: 'POST', body: { productId: 65 } })

    expect(fetchMock).toHaveBeenCalledTimes(2)
    expect(fetchMock.mock.calls[0][0]).toBe('http://localhost:8080/api/auth/csrf')
    expect(fetchMock.mock.calls[1][0]).toBe('http://localhost:8080/api/cart/add')
    expect(fetchMock.mock.calls[1][1].headers.get('X-XSRF-TOKEN')).toBe('fresh-csrf-token')
    expect(fetchMock.mock.calls[1][1].credentials).toBe('include')
  })
})
