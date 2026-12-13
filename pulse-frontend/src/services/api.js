const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'

export async function apiFetch(endpoint, options = {}) {
  const token = localStorage.getItem('pulse_token')

  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  }

  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers,
  })

  // Si el token expiró o es inválido, cerramos sesión limpia
  if (response.status === 401 || response.status === 403) {
    localStorage.removeItem('pulse_token')
    localStorage.removeItem('pulse_user')
    // Avisa a AuthProvider para que el estado de React también cierre la sesión
    window.dispatchEvent(new Event('pulse:session-expired'))
  }

  const data = await response.json().catch(() => null)

  if (!response.ok) {
    throw new Error(data?.message || data?.detail || 'Error al comunicarse con el servidor')
  }

  return data
}