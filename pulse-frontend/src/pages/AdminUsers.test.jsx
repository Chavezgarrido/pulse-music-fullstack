import React from 'react'
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import AdminUsers from './AdminUsers'

const renderAdmin = () =>
  render(
    <MemoryRouter>
      <AdminUsers />
    </MemoryRouter>
  )

describe('AdminUsers', () => {
  beforeEach(() => vi.stubGlobal('fetch', vi.fn()))
  afterEach(() => vi.unstubAllGlobals())

  it('lista los usuarios que devuelve GET /admin/users', async () => {
    fetch.mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => [
        { id: 1, name: 'Administrador Pulse', email: 'admin@pulse.cl', role: 'ADMIN' },
        { id: 2, name: 'Ana', email: 'ana@t.cl', role: 'USER' },
      ],
    })
    renderAdmin()
    expect(await screen.findByText('admin@pulse.cl')).toBeInTheDocument()
    expect(screen.getByText('ana@t.cl')).toBeInTheDocument()
    expect(screen.getByText('2 usuarios registrados')).toBeInTheDocument()
  })

  it('muestra el error cuando el servidor rechaza la petición', async () => {
    fetch.mockResolvedValue({ ok: false, status: 403, json: async () => null })
    renderAdmin()
    expect(await screen.findByRole('alert')).toBeInTheDocument()
  })
})
