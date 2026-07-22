import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import type { Pageable } from '@/types/api'
import * as usersApi from './api'
import type { PasswordUpdateRequest, UserRequest, UserUpdateRequest } from './types'

export const usersKeys = {
  all: ['users'] as const,
  list: (pageable?: Pageable) => [...usersKeys.all, 'list', pageable] as const,
  detail: (id: number) => [...usersKeys.all, 'detail', id] as const,
}

export function useUsers(pageable?: Pageable) {
  return useQuery({
    queryKey: usersKeys.list(pageable),
    queryFn: () => usersApi.listUsers(pageable),
  })
}

export function useUser(id: number) {
  return useQuery({
    queryKey: usersKeys.detail(id),
    queryFn: () => usersApi.getUser(id),
    enabled: Number.isFinite(id),
  })
}

export function useCreateUser() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: UserRequest) => usersApi.createUser(payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: usersKeys.all }),
  })
}

export function useUpdateUser(id: number) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: UserUpdateRequest) => usersApi.updateUser(id, payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: usersKeys.detail(id) })
      queryClient.invalidateQueries({ queryKey: usersKeys.all })
    },
  })
}

export function useUpdateUserPassword(id: number) {
  return useMutation({
    mutationFn: (payload: PasswordUpdateRequest) => usersApi.updateUserPassword(id, payload),
  })
}

export function useDeleteUser() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => usersApi.deleteUser(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: usersKeys.all }),
  })
}
