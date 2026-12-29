import { createContext, useContext, useEffect, useState, useCallback } from 'react'
import api from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('oes_user')
      return saved ? JSON.parse(saved) : null
    } catch {
      return null
    }
  })
  const [token, setToken] = useState(() => localStorage.getItem('oes_token'))
  const [loading, setLoading] = useState(Boolean(localStorage.getItem('oes_token')))

  useEffect(() => {
    let active = true
    async function verify() {
      if (!token) {
        setLoading(false)
        return
      }
      try {
        const { data } = await api.get('/api/auth/me')
        if (active && data?.data) {
          setUser(data.data)
          localStorage.setItem('oes_user', JSON.stringify(data.data))
        }
      } catch {
        if (active) {
          localStorage.removeItem('oes_token')
          localStorage.removeItem('oes_user')
          setToken(null)
          setUser(null)
        }
      } finally {
        if (active) setLoading(false)
      }
    }
    verify()
    return () => { active = false }
  }, [token])

  const login = useCallback(async (email, password) => {
    const { data } = await api.post('/api/auth/login', { email, password })
    const payload = data.data
    localStorage.setItem('oes_token', payload.token)
    localStorage.setItem('oes_user', JSON.stringify(payload.user))
    setToken(payload.token)
    setUser(payload.user)
    return payload.user
  }, [])

  const register = useCallback(async (form) => {
    const { data } = await api.post('/api/auth/register', form)
    const payload = data.data
    localStorage.setItem('oes_token', payload.token)
    localStorage.setItem('oes_user', JSON.stringify(payload.user))
    setToken(payload.token)
    setUser(payload.user)
    return payload.user
  }, [])

  const logout = useCallback(async () => {
    try {
      await api.post('/api/auth/logout')
    } catch {
      // ignore logout network errors
    } finally {
      localStorage.removeItem('oes_token')
      localStorage.removeItem('oes_user')
      setToken(null)
      setUser(null)
    }
  }, [])

  const value = { user, token, loading, login, register, logout, isAuthenticated: Boolean(user && token) }
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider')
  return ctx
}

export function roleHomePath(role) {
  if (role === 'ROLE_ADMIN') return '/admin'
  if (role === 'ROLE_FACULTY') return '/faculty'
  return '/student'
}
