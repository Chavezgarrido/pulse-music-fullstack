import React from 'react'
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { render, screen, fireEvent } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import Register from './Register'
import { AuthProvider } from '../context/AuthContext'

function renderRegister() {
  return render(
    <AuthProvider>
      <MemoryRouter>
        <Register />
      </MemoryRouter>
    </AuthProvider>
  )
}

function llenar({ nombre = 'Ana', correo = 'ana@t.cl', pass = 'secreto1', repetir = 'secreto1' }) {
  fireEvent.change(screen.getByPlaceholderText('Tu nombre'), { target: { value: nombre } })
  fireEvent.change(screen.getByPlaceholderText('nombre@ejemplo.com'), { target: { value: correo } })
  fireEvent.change(screen.getByPlaceholderText('Mínimo 6 caracteres'), { target: { value: pass } })
  fireEvent.change(screen.getByPlaceholderText('Repite tu contraseña'), { target: { value: repetir } })
  fireEvent.submit(screen.getByPlaceholderText('Tu nombre').closest('form'))
}

describe('Register - validación de formulario', () => {
  beforeEach(() => vi.stubGlobal('fetch', vi.fn()))
  afterEach(() => {
    vi.unstubAllGlobals()
    localStorage.clear()
  })

  it('exige completar todos los campos', () => {
    renderRegister()
    llenar({ nombre: '' })
    expect(screen.getByRole('alert')).toHaveTextContent('completa todos los campos')
    expect(fetch).not.toHaveBeenCalled()
  })

  it('rechaza un correo con formato inválido', () => {
    renderRegister()
    llenar({ correo: 'correo-malo' })
    expect(screen.getByRole('alert')).toHaveTextContent('correo electrónico válido')
  })

  it('rechaza contraseñas de menos de 6 caracteres', () => {
    renderRegister()
    llenar({ pass: '123', repetir: '123' })
    expect(screen.getByRole('alert')).toHaveTextContent('al menos 6 caracteres')
  })

  it('rechaza contraseñas que no coinciden', () => {
    renderRegister()
    llenar({ repetir: 'otra-cosa' })
    expect(screen.getByRole('alert')).toHaveTextContent('no coinciden')
    expect(fetch).not.toHaveBeenCalled()
  })
})
