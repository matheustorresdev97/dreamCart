import type { Category } from '@/features/categories/types'

export interface Product {
  id: number
  name: string
  brand: string
  price: number
  inventory: number
  description: string
  category: Category
}

export interface ProductRequest {
  name: string
  brand: string
  price: number
  inventory: number
  description: string
  categoryId: number
}
