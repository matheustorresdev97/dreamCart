import { apiClient, pageableQuery } from '@/lib/api-client'
import type { Page, Pageable } from '@/types/api'
import type {
  Order,
  OrderItem,
  OrderItemRequest,
  OrderItemUpdateRequest,
  OrderRequest,
  OrderStatusUpdateRequest,
} from './types'

export function listOrders(pageable?: Pageable) {
  return apiClient.get<Page<Order>>(`/api/orders${pageableQuery(pageable)}`)
}

export function getOrder(id: number) {
  return apiClient.get<Order>(`/api/orders/${id}`)
}

export function getOrdersByUserId(userId: number, pageable?: Pageable) {
  return apiClient.get<Page<Order>>(`/api/orders/user/${userId}${pageableQuery(pageable)}`)
}

export function createOrder(payload: OrderRequest) {
  return apiClient.post<Order>('/api/orders', payload)
}

export function updateOrderStatus(id: number, payload: OrderStatusUpdateRequest) {
  return apiClient.put<Order>(`/api/orders/${id}/status`, payload)
}

export function deleteOrder(id: number) {
  return apiClient.delete<void>(`/api/orders/${id}`)
}

export function listOrderItems(pageable?: Pageable) {
  return apiClient.get<Page<OrderItem>>(`/api/order-items${pageableQuery(pageable)}`)
}

export function getOrderItem(id: number) {
  return apiClient.get<OrderItem>(`/api/order-items/${id}`)
}

export function addOrderItem(payload: OrderItemRequest) {
  return apiClient.post<OrderItem>('/api/order-items', payload)
}

export function updateOrderItem(id: number, payload: OrderItemUpdateRequest) {
  return apiClient.put<OrderItem>(`/api/order-items/${id}`, payload)
}

export function removeOrderItem(id: number) {
  return apiClient.delete<void>(`/api/order-items/${id}`)
}
