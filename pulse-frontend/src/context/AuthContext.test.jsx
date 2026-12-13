import React from 'react'
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { renderHook, act, waitFor } from '@testing-library/react'
import { AuthProvider, useAuth } from './AuthContext'

const wrapper = ({ children }) => <AuthProvider>{children}</AuthProvider>

const respuesta = (role = 'USER', name = 'Ana') => ({
  ok: true,
  status: 200,
  json: async () => ({ token: 'tk-' + role, name, email: 'ana@t.cl', isPremium: false, role }),
})


// Tras iniciar sesión, AuthProvider renueva el token solo (POST /auth/refresh).
// Se espera a que esa llamada termine para que las pruebas no dependan del orden de los tiempos.
async function iniciarSesion(result) {
  await act(async () => {
    await result.current.login('a@t.cl', 'x')
  })
  await waitFor(() =>
    expect(fetch.mock.calls.some((c) => String(c[0]).endsWith('/auth/refresh'))).toBe(true)
  )
  await act(async () => {})
}

describe('AuthContext', () => {
  beforeEach(() => vi.stubGlobal('fetch', vi.fn()))
  afterEach(() => {
    vi.unstubAllGlobals()
    localStorage.clear()
  })

  it('login guarda token y usuario con su rol', async () => {
    fetch.mockResolvedValue(respuesta('ADMIN'))
    const { result } = renderHook(() => useAuth(), { wrapper })
    await iniciarSesion(result)
    expect(result.current.user.role).toBe('ADMIN')
    expect(result.current.isAdmin).toBe(true)
    expect(localStorage.getItem('pulse_token')).toBe('tk-ADMIN')
  })

  it('un usuario común no es admin', async () => {
    fetch.mockResolvedValue(respuesta('USER'))
    const { result } = renderHook(() => useAuth(), { wrapper })
    await iniciarSesion(result)
    expect(result.current.isAdmin).toBe(false)
  })

  it('la sesión se recupera al recargar (persistencia en localStorage)', () => {
    localStorage.setItem('pulse_token', 'tk')
    localStorage.setItem('pulse_user', JSON.stringify({ name: 'Luis', email: 'l@t.cl', isPremium: true, role: 'USER' }))
    fetch.mockResolvedValue(respuesta('USER', 'Luis'))
    const { result } = renderHook(() => useAuth(), { wrapper })
    expect(result.current.user.name).toBe('Luis')
    expect(result.current.isPremium).toBe(true)
  })

  it('logout borra la sesión', async () => {
    fetch.mockResolvedValue(respuesta())
    const { result } = renderHook(() => useAuth(), { wrapper })
    await iniciarSesion(result)
    act(() => result.current.logout())
    expect(result.current.user).toBeNull()
    expect(localStorage.getItem('pulse_token')).toBeNull()
  })

  it('updateProfile hace PUT /users/me y actualiza el usuario', async () => {
    fetch.mockResolvedValue(respuesta('USER', 'Ana'))
    const { result } = renderHook(() => useAuth(), { wrapper })
    await iniciarSesion(result)
    fetch.mockResolvedValue(respuesta('USER', 'Ana Nueva'))
    await act(async () => {
      await result.current.updateProfile('Ana Nueva', 'ana@t.cl')
    })
    const ultima = fetch.mock.calls.at(-1)
    expect(ultima[0]).toMatch(/\/users\/me$/)
    expect(ultima[1].method).toBe('PUT')
    expect(result.current.user.name).toBe('Ana Nueva')
  })

  it('deleteAccount hace DELETE /users/me y cierra la sesión', async () => {
    fetch.mockResolvedValue(respuesta())
    const { result } = renderHook(() => useAuth(), { wrapper })
    await iniciarSesion(result)
    fetch.mockResolvedValue({ ok: true, status: 204, json: async () => null })
    await act(async () => {
      await result.current.deleteAccount()
    })
    expect(fetch.mock.calls.at(-1)[1].method).toBe('DELETE')
    expect(result.current.user).toBeNull()
  })

  it('refreshSession llama a POST /auth/refresh y guarda el token nuevo', async () => {
    fetch.mockResolvedValue(respuesta('USER'))
    const { result } = renderHook(() => useAuth(), { wrapper })
    await iniciarSesion(result)
    fetch.mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => ({ token: 'token-renovado', name: 'Ana', email: 'ana@t.cl', isPremium: false, role: 'USER' }),
    })
    await act(async () => {
      await result.current.refreshSession()
    })
    expect(fetch.mock.calls.at(-1)[0]).toMatch(/\/auth\/refresh$/)
    expect(localStorage.getItem('pulse_token')).toBe('token-renovado')
  })

  it('cierra la sesión de React cuando apiFetch avisa que el token expiró', async () => {
    fetch.mockResolvedValue(respuesta())
    const { result } = renderHook(() => useAuth(), { wrapper })
    await iniciarSesion(result)
    act(() => {
      window.dispatchEvent(new Event('pulse:session-expired'))
    })
    await waitFor(() => expect(result.current.user).toBeNull())
  })

  it('upgradeToPremium y cancelPremium actualizan el estado premium', async () => {
    fetch.mockResolvedValue(respuesta())
    const { result } = renderHook(() => useAuth(), { wrapper })
    await iniciarSesion(result)
    fetch.mockResolvedValue({ ok: true, status: 200, json: async () => ({ isPremium: true }) })
    await act(async () => {
      await result.current.upgradeToPremium('tarjeta', '4111')
    })
    expect(result.current.isPremium).toBe(true)
    fetch.mockResolvedValue({ ok: true, status: 200, json: async () => ({ isPremium: false }) })
    await act(async () => {
      await result.current.cancelPremium()
    })
    expect(result.current.isPremium).toBe(false)
  })

  it('useAuth fuera de AuthProvider lanza error', () => {
    const spy = vi.spyOn(console, 'error').mockImplementation(() => {})
    expect(() => renderHook(() => useAuth())).toThrow(/AuthProvider/)
    spy.mockRestore()
  })
})
