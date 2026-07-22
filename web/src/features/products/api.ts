import { apiClient, buildQuery, pageableQuery } from '@/lib/api-client'
import type { Page, Pageable } from '@/types/api'
import type { Product, ProductRequest } from './types'

export function listProducts(pageable?: Pageable) {
  return apiClient.get<Page<Product>>(`/api/products${pageableQuery(pageable)}`)
}

export function getProduct(id: number) {
  return apiClient.get<Product>(`/api/products/${id}`)
}

export function createProduct(payload: ProductRequest) {
  return apiClient.post<Product>('/api/products', payload)
}

export function updateProduct(id: number, payload: ProductRequest) {
  return apiClient.put<Product>(`/api/products/${id}`, payload)
}

export function deleteProduct(id: number) {
  return apiClient.delete<void>(`/api/products/${id}`)
}

export function searchProductsByBrandAndName(brand: string, name: string, pageable?: Pageable) {
  return apiClient.get<Page<Product>>(
    `/api/products/search/brand-and-name${pageableQuery(pageable, { brand, name })}`,
  )
}

export function searchProductsByCategoryAndBrand(categoryId: number, brand: string, pageable?: Pageable) {
  return apiClient.get<Page<Product>>(
    `/api/products/search/category-and-brand${pageableQuery(pageable, { categoryId, brand })}`,
  )
}

export function searchProductsByName(name: string, pageable?: Pageable) {
  return apiClient.get<Page<Product>>(`/api/products/search/name${pageableQuery(pageable, { name })}`)
}

export function searchProductsByBrand(brand: string, pageable?: Pageable) {
  return apiClient.get<Page<Product>>(`/api/products/search/brand${pageableQuery(pageable, { brand })}`)
}

export function searchProductsByCategory(categoryId: number, pageable?: Pageable) {
  return apiClient.get<Page<Product>>(`/api/products/search/category${pageableQuery(pageable, { categoryId })}`)
}

export function countProductsByBrandAndName(brand: string, name: string) {
  return apiClient.get<number>(`/api/products/count${buildQuery({ brand, name })}`)
}
