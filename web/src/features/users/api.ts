import { apiClient, pageableQuery } from '@/lib/api-client'
import type { Page, Pageable } from '@/types/api'
import type { PasswordUpdateRequest, User, UserRequest, UserUpdateRequest } from './types'

export function listUsers(pageable?: Pageable) {
  return apiClient.get<Page<User>>(`/api/users${pageableQuery(pageable)}`)
}

export function getUser(id: number) {
  return apiClient.get<User>(`/api/users/${id}`)
}

export function createUser(payload: UserRequest) {
  return apiClient.post<User>('/api/users', payload)
}

export function updateUser(id: number, payload: UserUpdateRequest) {
  return apiClient.put<User>(`/api/users/${id}`, payload)
}

export function updateUserPassword(id: number, payload: PasswordUpdateRequest) {
  return apiClient.put<void>(`/api/users/${id}/password`, payload)
}

export function deleteUser(id: number) {
  return apiClient.delete<void>(`/api/users/${id}`)
}
