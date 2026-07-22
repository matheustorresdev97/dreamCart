import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from 'react'
import { decodeJwt, isJwtExpired } from '@/lib/jwt'
import { clearToken, getToken, setToken as persistToken } from '@/lib/token-storage'
import type { AuthUser } from './types'

function userFromToken(token: string | null): AuthUser | null {
  if (!token) return null
  try {
    const payload = decodeJwt(token)
    if (isJwtExpired(payload)) return null
    return { id: payload.userId, email: payload.sub, roles: payload.roles }
  } catch {
    return null
  }
}

interface AuthContextValue {
  user: AuthUser | null
  isAuthenticated: boolean
  setToken: (token: string) => void
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(() => userFromToken(getToken()))

  const setToken = useCallback((token: string) => {
    persistToken(token)
    setUser(userFromToken(token))
  }, [])

  const logout = useCallback(() => {
    clearToken()
    setUser(null)
  }, [])

  const value = useMemo<AuthContextValue>(
    () => ({ user, isAuthenticated: user !== null, setToken, logout }),
    [user, setToken, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuthContext(): AuthContextValue {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuthContext deve ser usado dentro de um AuthProvider')
  }
  return context
}
