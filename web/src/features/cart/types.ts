import type { Product } from '@/features/products/types'
import type { User } from '@/features/users/types'

export interface CartItem {
  id: number
  quantity: number
  unitPrice: number
  totalPrice: number
  product: Product
  cartId: number
}

export interface Cart {
  id: number
  totalAmount: number
  user: User
  items: CartItem[]
}

export interface CartRequest {
  userId: number
}

export interface CartItemRequest {
  cartId: number
  productId: number
  quantity: number
}

export interface CartItemUpdateRequest {
  quantity: number
}
