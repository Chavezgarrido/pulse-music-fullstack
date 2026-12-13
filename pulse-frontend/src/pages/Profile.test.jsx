import React from 'react'
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter, Routes, Route } from 'react-router-dom'
import Profile from './Profile'
import { AuthProvider } from '../context/AuthContext'

function sesion() {
  localStorage.setItem('pulse_token', 'tk')
  localStorage.setItem(
    'pulse_user',
    JSON.stringify({ name: 'Ana', email: 'ana@t.cl', isPremium: false, role: 'USER' })
  )
}

function renderPerfil() {
  return render(
    <AuthProvider>
      <MemoryRouter initialEntries={['/profile']}>
        <Routes>
          <Route path="/profile" element={<Profile />} />
          <Route path="/login" element={<p>Pantalla login</p>} />
        </Routes>
      </MemoryRouter>
    </AuthProvider>
  )
}

const ok = (body, status = 200) => ({ ok: true, status, json: async () => body })
const guardar = () => fireEvent.click(screen.getByRole('button', { name: /guardar cambios/i }))

describe('Profile - edición de perfil y eliminación de cuenta', () => {
  beforeEach(() => {
    sesion()
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(ok({ token: 'tk', name: 'Ana', email: 'ana@t.cl', isPremium: false, role: 'USER' })))
  })
  afterEach(() => {
    vi.unstubAllGlobals()
    vi.restoreAllMocks()
    localStorage.clear()
  })

  it('carga el formulario con los datos actuales del usuario', () => {
    renderPerfil()
    expect(screen.getByLabelText('Nombre')).toHaveValue('Ana')
    expect(screen.getByLabelText('Correo electrónico')).toHaveValue('ana@t.cl')
  })

  it('exige nombre y correo', () => {
    renderPerfil()
    fireEvent.change(screen.getByLabelText('Nombre'), { target: { value: '' } })
    guardar()
    expect(screen.getByRole('alert')).toHaveTextContent('obligatorios')
  })

  it('rechaza un correo inválido', () => {
    renderPerfil()
    fireEvent.change(screen.getByLabelText('Correo electrónico'), { target: { value: 'malo' } })
    guardar()
    expect(screen.getByRole('alert')).toHaveTextContent('correo electrónico válido')
  })

  it('rechaza una nueva contraseña de menos de 6 caracteres', () => {
    renderPerfil()
    fireEvent.change(screen.getByLabelText(/nueva contraseña/i), { target: { value: '123' } })
    guardar()
    expect(screen.getByRole('alert')).toHaveTextContent('al menos 6 caracteres')
  })

  it('guarda los cambios con PUT /users/me y muestra confirmación', async () => {
    renderPerfil()
    fetch.mockResolvedValue(ok({ token: 'tk2', name: 'Ana Nueva', email: 'ana@t.cl', isPremium: false, role: 'USER' }))
    fireEvent.change(screen.getByLabelText('Nombre'), { target: { value: 'Ana Nueva' } })
    guardar()
    expect(await screen.findByText(/se actualizaron correctamente/i)).toBeInTheDocument()
    const llamada = fetch.mock.calls.find((c) => c[1]?.method === 'PUT')
    expect(llamada[0]).toMatch(/\/users\/me$/)
    expect(JSON.parse(llamada[1].body)).toEqual({ name: 'Ana Nueva', email: 'ana@t.cl' })
  })

  it('si el servidor rechaza el cambio muestra su mensaje', async () => {
    renderPerfil()
    fetch.mockResolvedValue({ ok: false, status: 400, json: async () => ({ message: 'El correo ya está registrado' }) })
    guardar()
    expect(await screen.findByText('El correo ya está registrado')).toBeInTheDocument()
  })

  it('eliminar cuenta pide confirmación y no borra si se cancela', () => {
    vi.spyOn(window, 'confirm').mockReturnValue(false)
    renderPerfil()
    fireEvent.click(screen.getByRole('button', { name: /eliminar mi cuenta/i }))
    expect(fetch.mock.calls.some((c) => c[1]?.method === 'DELETE')).toBe(false)
  })

  it('eliminar cuenta confirmada hace DELETE, cierra sesión y va a /login', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true)
    renderPerfil()
    fetch.mockResolvedValue(ok(null, 204))
    fireEvent.click(screen.getByRole('button', { name: /eliminar mi cuenta/i }))
    expect(await screen.findByText('Pantalla login')).toBeInTheDocument()
    expect(fetch.mock.calls.some((c) => c[1]?.method === 'DELETE')).toBe(true)
    await waitFor(() => expect(localStorage.getItem('pulse_token')).toBeNull())
  })
})
