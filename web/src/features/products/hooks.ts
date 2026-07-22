import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import type { Pageable } from '@/types/api'
import * as productsApi from './api'
import type { ProductRequest } from './types'

export const productsKeys = {
  all: ['products'] as const,
  list: (pageable?: Pageable) => [...productsKeys.all, 'list', pageable] as const,
  detail: (id: number) => [...productsKeys.all, 'detail', id] as const,
  search: (kind: string, params: Record<string, unknown>, pageable?: Pageable) =>
    [...productsKeys.all, 'search', kind, params, pageable] as const,
  count: (brand: string, name: string) => [...productsKeys.all, 'count', brand, name] as const,
}

export function useProducts(pageable?: Pageable, options?: { enabled?: boolean }) {
  return useQuery({
    queryKey: productsKeys.list(pageable),
    queryFn: () => productsApi.listProducts(pageable),
    enabled: options?.enabled ?? true,
  })
}

export function useProduct(id: number) {
  return useQuery({
    queryKey: productsKeys.detail(id),
    queryFn: () => productsApi.getProduct(id),
    enabled: Number.isFinite(id),
  })
}

export function useProductsByName(name: string, pageable?: Pageable, options?: { enabled?: boolean }) {
  return useQuery({
    queryKey: productsKeys.search('name', { name }, pageable),
    queryFn: () => productsApi.searchProductsByName(name, pageable),
    enabled: name.length > 0 && (options?.enabled ?? true),
  })
}

export function useProductsByBrand(brand: string, pageable?: Pageable) {
  return useQuery({
    queryKey: productsKeys.search('brand', { brand }, pageable),
    queryFn: () => productsApi.searchProductsByBrand(brand, pageable),
    enabled: brand.length > 0,
  })
}

export function useProductsByCategory(categoryId: number, pageable?: Pageable, options?: { enabled?: boolean }) {
  return useQuery({
    queryKey: productsKeys.search('category', { categoryId }, pageable),
    queryFn: () => productsApi.searchProductsByCategory(categoryId, pageable),
    enabled: Number.isFinite(categoryId) && (options?.enabled ?? true),
  })
}

export function useProductsByCategoryAndBrand(categoryId: number, brand: string, pageable?: Pageable) {
  return useQuery({
    queryKey: productsKeys.search('category-and-brand', { categoryId, brand }, pageable),
    queryFn: () => productsApi.searchProductsByCategoryAndBrand(categoryId, brand, pageable),
    enabled: Number.isFinite(categoryId) && brand.length > 0,
  })
}

export function useProductsByBrandAndName(brand: string, name: string, pageable?: Pageable) {
  return useQuery({
    queryKey: productsKeys.search('brand-and-name', { brand, name }, pageable),
    queryFn: () => productsApi.searchProductsByBrandAndName(brand, name, pageable),
    enabled: brand.length > 0 && name.length > 0,
  })
}

export function useProductCount(brand: string, name: string) {
  return useQuery({
    queryKey: productsKeys.count(brand, name),
    queryFn: () => productsApi.countProductsByBrandAndName(brand, name),
    enabled: brand.length > 0 && name.length > 0,
  })
}

export function useCreateProduct() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: ProductRequest) => productsApi.createProduct(payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: productsKeys.all }),
  })
}

export function useUpdateProduct(id: number) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: ProductRequest) => productsApi.updateProduct(id, payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: productsKeys.detail(id) })
      queryClient.invalidateQueries({ queryKey: productsKeys.all })
    },
  })
}

export function useDeleteProduct() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => productsApi.deleteProduct(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: productsKeys.all }),
  })
}
