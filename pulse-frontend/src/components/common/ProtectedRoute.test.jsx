import React from 'react'
import { describe, it, expect, afterEach } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter, Routes, Route } from 'react-router-dom'
import ProtectedRoute from './ProtectedRoute'
import { AuthProvider } from '../../context/AuthContext'

function guardarSesion(role) {
  localStorage.setItem('pulse_token', 'token-falso')
  localStorage.setItem(
    'pulse_user',
    JSON.stringify({ name: 'Test', email: 't@t.cl', isPremium: false, role })
  )
}

function renderRuta(adminOnly) {
  return render(
    <AuthProvider>
      <MemoryRouter initialEntries={['/privada']}>
        <Routes>
          <Route path="/login" element={<p>Pantalla login</p>} />
          <Route path="/" element={<p>Pantalla inicio</p>} />
          <Route
            path="/privada"
            element={
              <ProtectedRoute adminOnly={adminOnly}>
                <p>Contenido privado</p>
              </ProtectedRoute>
            }
          />
        </Routes>
      </MemoryRouter>
    </AuthProvider>
  )
}

describe('ProtectedRoute', () => {
  afterEach(() => localStorage.clear())

  it('redirige a /login si no hay sesión', () => {
    renderRuta(false)
    expect(screen.getByText('Pantalla login')).toBeInTheDocument()
  })

  it('muestra el contenido si hay sesión', () => {
    guardarSesion('USER')
    renderRuta(false)
    expect(screen.getByText('Contenido privado')).toBeInTheDocument()
  })

  it('redirige al inicio si la ruta es de admin y el rol es USER', () => {
    guardarSesion('USER')
    renderRuta(true)
    expect(screen.getByText('Pantalla inicio')).toBeInTheDocument()
  })

  it('permite el acceso a un ADMIN en ruta de admin', () => {
    guardarSesion('ADMIN')
    renderRuta(true)
    expect(screen.getByText('Contenido privado')).toBeInTheDocument()
  })
})
