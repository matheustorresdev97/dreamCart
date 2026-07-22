import { apiClient, buildQuery, pageableQuery } from '@/lib/api-client'
import type { Page, Pageable } from '@/types/api'
import type { Category, CategoryRequest } from './types'

export function listCategories(pageable?: Pageable) {
  return apiClient.get<Page<Category>>(`/api/categories${pageableQuery(pageable)}`)
}

export function getCategory(id: number) {
  return apiClient.get<Category>(`/api/categories/${id}`)
}

export function findCategoryByName(name: string) {
  return apiClient.get<Category>(`/api/categories/search${buildQuery({ name })}`)
}

export function createCategory(payload: CategoryRequest) {
  return apiClient.post<Category>('/api/categories', payload)
}

export function updateCategory(id: number, payload: CategoryRequest) {
  return apiClient.put<Category>(`/api/categories/${id}`, payload)
}

export function deleteCategory(id: number) {
  return apiClient.delete<void>(`/api/categories/${id}`)
}
