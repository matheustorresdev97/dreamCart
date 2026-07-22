import { apiClient } from '@/lib/api-client'
import type { AuthResponse, LoginRequest, RegisterRequest, RegisteredUser } from './types'

export function login(payload: LoginRequest) {
  return apiClient.post<AuthResponse>('/api/auth/login', payload, { auth: false })
}

export function register(payload: RegisterRequest) {
  return apiClient.post<RegisteredUser>('/api/auth/register', payload, { auth: false })
}
