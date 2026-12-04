import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from 'react'
import { api, tokenStorage, userStorage } from '../api/client'
import type { AuthResponse, User } from '../api/types'

interface RegisterPayload {
  username: string
  password: string
  fullName: string
  email?: string
  phone?: string
  studentId?: string
}

interface AuthContextValue {
  user: User | null
  login: (username: string, password: string) => Promise<User>
  register: (payload: RegisterPayload) => Promise<User>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(() => userStorage.get() as User | null)

  const applySession = useCallback((session: AuthResponse) => {
    tokenStorage.set(session.token)
    userStorage.set(session.user)
    setUser(session.user)
    return session.user
  }, [])

  const login = useCallback(
    async (username: string, password: string) => {
      const { data } = await api.post<AuthResponse>('/auth/login', { username, password })
      return applySession(data)
    },
    [applySession],
  )

  const register = useCallback(
    async (payload: RegisterPayload) => {
      const { data } = await api.post<AuthResponse>('/auth/register', payload)
      return applySession(data)
    },
    [applySession],
  )

  const logout = useCallback(() => {
    tokenStorage.clear()
    setUser(null)
  }, [])

  const value = useMemo(() => ({ user, login, register, logout }), [user, login, register, logout])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider')
  }
  return context
}
