import { apiClient } from '@/lib/api-client'
import type { Order } from '@/features/orders/types'

export function checkout(userId: number) {
  return apiClient.post<Order>(`/api/checkout/${userId}`)
}
