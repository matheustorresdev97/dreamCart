import type { Product } from '@/features/products/types'
import type { User } from '@/features/users/types'

export type OrderStatus = 'PENDING' | 'PROCESSING' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'

export interface OrderItem {
  id: number
  quantity: number
  price: number
  product: Product
  orderId: number
}

export interface Order {
  id: number
  orderDate: string
  totalAmount: number
  orderStatus: OrderStatus
  user: User
  items: OrderItem[]
}

export interface OrderRequest {
  userId: number
}

export interface OrderItemRequest {
  orderId: number
  productId: number
  quantity: number
}

export interface OrderItemUpdateRequest {
  quantity: number
}

export interface OrderStatusUpdateRequest {
  status: OrderStatus
}
