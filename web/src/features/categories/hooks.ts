import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import type { Pageable } from '@/types/api'
import * as categoriesApi from './api'
import type { CategoryRequest } from './types'

export const categoriesKeys = {
  all: ['categories'] as const,
  list: (pageable?: Pageable) => [...categoriesKeys.all, 'list', pageable] as const,
  detail: (id: number) => [...categoriesKeys.all, 'detail', id] as const,
  search: (name: string) => [...categoriesKeys.all, 'search', name] as const,
}

export function useCategories(pageable?: Pageable) {
  return useQuery({
    queryKey: categoriesKeys.list(pageable),
    queryFn: () => categoriesApi.listCategories(pageable),
  })
}

export function useCategory(id: number) {
  return useQuery({
    queryKey: categoriesKeys.detail(id),
    queryFn: () => categoriesApi.getCategory(id),
    enabled: Number.isFinite(id),
  })
}

export function useCategorySearch(name: string) {
  return useQuery({
    queryKey: categoriesKeys.search(name),
    queryFn: () => categoriesApi.findCategoryByName(name),
    enabled: name.length > 0,
  })
}

export function useCreateCategory() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: CategoryRequest) => categoriesApi.createCategory(payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: categoriesKeys.all }),
  })
}

export function useUpdateCategory(id: number) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: CategoryRequest) => categoriesApi.updateCategory(id, payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: categoriesKeys.all }),
  })
}

export function useDeleteCategory() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => categoriesApi.deleteCategory(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: categoriesKeys.all }),
  })
}
