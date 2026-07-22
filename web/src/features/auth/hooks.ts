import { useMutation } from '@tanstack/react-query'
import * as authApi from './api'
import { useAuthContext } from './context'
import type { LoginRequest, RegisterRequest } from './types'

export { useAuthContext as useAuth } from './context'

export function useLogin() {
  const { setToken } = useAuthContext()
  return useMutation({
    mutationFn: (payload: LoginRequest) => authApi.login(payload),
    onSuccess: (data) => setToken(data.token),
  })
}

export function useRegister() {
  return useMutation({
    mutationFn: (payload: RegisterRequest) => authApi.register(payload),
  })
}

export function useLogout() {
  const { logout } = useAuthContext()
  return logout
}
