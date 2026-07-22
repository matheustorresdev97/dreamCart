import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import type { Pageable } from '@/types/api'
import * as ordersApi from './api'
import type { OrderItemRequest, OrderItemUpdateRequest, OrderRequest, OrderStatusUpdateRequest } from './types'

export const ordersKeys = {
  all: ['orders'] as const,
  list: (pageable?: Pageable) => [...ordersKeys.all, 'list', pageable] as const,
  detail: (id: number) => [...ordersKeys.all, 'detail', id] as const,
  byUser: (userId: number, pageable?: Pageable) => [...ordersKeys.all, 'user', userId, pageable] as const,
  items: ['order-items'] as const,
  itemDetail: (id: number) => [...ordersKeys.items, 'detail', id] as const,
}

export function useOrders(pageable?: Pageable) {
  return useQuery({
    queryKey: ordersKeys.list(pageable),
    queryFn: () => ordersApi.listOrders(pageable),
  })
}

export function useOrder(id: number) {
  return useQuery({
    queryKey: ordersKeys.detail(id),
    queryFn: () => ordersApi.getOrder(id),
    enabled: Number.isFinite(id),
  })
}

export function useOrdersByUserId(userId: number, pageable?: Pageable) {
  return useQuery({
    queryKey: ordersKeys.byUser(userId, pageable),
    queryFn: () => ordersApi.getOrdersByUserId(userId, pageable),
    enabled: Number.isFinite(userId),
  })
}

export function useCreateOrder() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: OrderRequest) => ordersApi.createOrder(payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ordersKeys.all }),
  })
}

export function useUpdateOrderStatus(id: number) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: OrderStatusUpdateRequest) => ordersApi.updateOrderStatus(id, payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ordersKeys.detail(id) })
      queryClient.invalidateQueries({ queryKey: ordersKeys.all })
    },
  })
}

export function useDeleteOrder() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => ordersApi.deleteOrder(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ordersKeys.all }),
  })
}

export function useOrderItem(id: number) {
  return useQuery({
    queryKey: ordersKeys.itemDetail(id),
    queryFn: () => ordersApi.getOrderItem(id),
    enabled: Number.isFinite(id),
  })
}

export function useAddOrderItem() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: OrderItemRequest) => ordersApi.addOrderItem(payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ordersKeys.all }),
  })
}

export function useUpdateOrderItem(id: number) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: OrderItemUpdateRequest) => ordersApi.updateOrderItem(id, payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ordersKeys.all }),
  })
}

export function useRemoveOrderItem() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => ordersApi.removeOrderItem(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ordersKeys.all }),
  })
}
