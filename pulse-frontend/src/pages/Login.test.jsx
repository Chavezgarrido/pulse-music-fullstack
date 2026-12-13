import React from 'react'
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import Login from './Login'
import { AuthProvider } from '../context/AuthContext'

function renderLogin() {
  return render(
    <AuthProvider>
      <MemoryRouter>
        <Login />
      </MemoryRouter>
    </AuthProvider>
  )
}

function enviar() {
  fireEvent.submit(screen.getByRole('button', { name: /entrar a pulse/i }).closest('form'))
}

describe('Login - validación de formulario', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })
  afterEach(() => {
    vi.unstubAllGlobals()
    localStorage.clear()
  })

  it('muestra error si los campos están vacíos y no llama a la API', () => {
    renderLogin()
    enviar()
    expect(screen.getByRole('alert')).toHaveTextContent('Por favor, completa todos los campos.')
    expect(fetch).not.toHaveBeenCalled()
  })

  it('con credenciales válidas llama al backend y guarda la sesión', async () => {
    fetch.mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => ({ token: 'abc', name: 'Ana', email: 'ana@t.cl', isPremium: false, role: 'USER' }),
    })
    renderLogin()
    fireEvent.change(screen.getByPlaceholderText('nombre@ejemplo.com'), { target: { value: 'ana@t.cl' } })
    fireEvent.change(screen.getByPlaceholderText('••••••••'), { target: { value: 'secreto1' } })
    enviar()
    await waitFor(() => expect(localStorage.getItem('pulse_token')).toBe('abc'))
    expect(fetch.mock.calls[0][0]).toMatch(/\/auth\/login$/)
  })

  it('muestra el mensaje del servidor si las credenciales son incorrectas', async () => {
    fetch.mockResolvedValue({
      ok: false,
      status: 400,
      json: async () => ({ message: 'Correo o contraseña incorrectos' }),
    })
    renderLogin()
    fireEvent.change(screen.getByPlaceholderText('nombre@ejemplo.com'), { target: { value: 'ana@t.cl' } })
    fireEvent.change(screen.getByPlaceholderText('••••••••'), { target: { value: 'mala' } })
    enviar()
    expect(await screen.findByRole('alert')).toHaveTextContent('Correo o contraseña incorrectos')
  })
})
