import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { apiFetch } from './api'

describe('apiFetch', () => {
  beforeEach(() => vi.stubGlobal('fetch', vi.fn()))
  afterEach(() => {
    vi.unstubAllGlobals()
    localStorage.clear()
  })

  it('envía el token JWT en la cabecera Authorization', async () => {
    localStorage.setItem('pulse_token', 'mi-token')
    fetch.mockResolvedValue({ ok: true, status: 200, json: async () => ({ ok: 1 }) })
    const data = await apiFetch('/users/me')
    expect(data).toEqual({ ok: 1 })
    expect(fetch.mock.calls[0][1].headers.Authorization).toBe('Bearer mi-token')
  })

  it('no envía Authorization si no hay sesión', async () => {
    fetch.mockResolvedValue({ ok: true, status: 200, json: async () => ({}) })
    await apiFetch('/auth/login')
    expect(fetch.mock.calls[0][1].headers.Authorization).toBeUndefined()
  })

  it('ante 401/403 limpia la sesión y avisa con el evento pulse:session-expired', async () => {
    localStorage.setItem('pulse_token', 'vencido')
    localStorage.setItem('pulse_user', '{}')
    const aviso = vi.fn()
    window.addEventListener('pulse:session-expired', aviso)
    fetch.mockResolvedValue({ ok: false, status: 403, json: async () => null })
    await expect(apiFetch('/admin/users')).rejects.toThrow()
    expect(localStorage.getItem('pulse_token')).toBeNull()
    expect(aviso).toHaveBeenCalledTimes(1)
    window.removeEventListener('pulse:session-expired', aviso)
  })

  it('lanza el mensaje del servidor cuando la respuesta no es ok', async () => {
    fetch.mockResolvedValue({ ok: false, status: 400, json: async () => ({ message: 'Dato inválido' }) })
    await expect(apiFetch('/x')).rejects.toThrow('Dato inválido')
  })
})
