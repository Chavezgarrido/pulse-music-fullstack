import React, { createContext, useContext, useState } from 'react'
import { apiFetch } from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('pulse_user')
      const token = localStorage.getItem('pulse_token')
      return saved && token ? JSON.parse(saved) : null
    } catch {
      return null
    }
  })

  const [isPremium, setIsPremium] = useState(() => {
    try {
      const saved = localStorage.getItem('pulse_user')
      return saved ? Boolean(JSON.parse(saved).isPremium) : false
    } catch {
      return false
    }
  })

  const saveSession = (authData) => {
    const userData = {
      name: authData.name,
      email: authData.email,
      isPremium: authData.isPremium,
    }
    localStorage.setItem('pulse_token', authData.token)
    localStorage.setItem('pulse_user', JSON.stringify(userData))
    setUser(userData)
    setIsPremium(Boolean(authData.isPremium))
  }

  const register = async (name, email, password) => {
    const data = await apiFetch('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ name, email, password }),
    })
    saveSession(data)
    return data
  }

  const login = async (email, password) => {
    const data = await apiFetch('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    })
    saveSession(data)
    return data
  }

  const logout = () => {
    localStorage.removeItem('pulse_token')
    localStorage.removeItem('pulse_user')
    setUser(null)
    setIsPremium(false)
  }

  const upgradeToPremium = async (metodo, numeroTarjeta = null) => {
    const data = await apiFetch('/subscriptions/upgrade', {
      method: 'POST',
      body: JSON.stringify({ metodo, numeroTarjeta }),
    })
    updatePremiumLocal(data.isPremium)
    return data
  }

  const cancelPremium = async () => {
    const data = await apiFetch('/subscriptions/cancel', {
      method: 'POST',
    })
    updatePremiumLocal(data.isPremium)
    return data
  }

  const updatePremiumLocal = (status) => {
    setIsPremium(status)
    setUser((prev) => {
      if (!prev) return null
      const updated = { ...prev, isPremium: status }
      localStorage.setItem('pulse_user', JSON.stringify(updated))
      return updated
    })
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        isPremium,
        register,
        login,
        logout,
        upgradeToPremium,
        cancelPremium,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth debe usarse dentro de un AuthProvider')
  }
  return context
}