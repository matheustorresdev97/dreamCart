import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import type { Pageable } from '@/types/api'
import * as cartApi from './api'
import type { CartItemRequest, CartItemUpdateRequest, CartRequest } from './types'

export const cartKeys = {
  all: ['carts'] as const,
  list: (pageable?: Pageable) => [...cartKeys.all, 'list', pageable] as const,
  detail: (id: number) => [...cartKeys.all, 'detail', id] as const,
  byUser: (userId: number) => [...cartKeys.all, 'user', userId] as const,
  items: ['cart-items'] as const,
  itemDetail: (id: number) => [...cartKeys.items, 'detail', id] as const,
}

export function useCarts(pageable?: Pageable) {
  return useQuery({
    queryKey: cartKeys.list(pageable),
    queryFn: () => cartApi.listCarts(pageable),
  })
}

export function useCart(id: number) {
  return useQuery({
    queryKey: cartKeys.detail(id),
    queryFn: () => cartApi.getCart(id),
    enabled: Number.isFinite(id),
  })
}

export function useCartByUserId(userId: number) {
  return useQuery({
    queryKey: cartKeys.byUser(userId),
    queryFn: () => cartApi.getCartByUserId(userId),
    enabled: Number.isFinite(userId),
  })
}

export function useMyCart(userId: number | undefined) {
  return useQuery({
    queryKey: cartKeys.byUser(userId ?? -1),
    queryFn: () => cartApi.getOrCreateCartByUserId(userId as number),
    enabled: userId !== undefined,
  })
}

export function useCreateCart() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: CartRequest) => cartApi.createCart(payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: cartKeys.all }),
  })
}

export function useDeleteCart() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => cartApi.deleteCart(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: cartKeys.all }),
  })
}

export function useCartItem(id: number) {
  return useQuery({
    queryKey: cartKeys.itemDetail(id),
    queryFn: () => cartApi.getCartItem(id),
    enabled: Number.isFinite(id),
  })
}

export function useAddCartItem() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: CartItemRequest) => cartApi.addCartItem(payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: cartKeys.all }),
  })
}

export function useUpdateCartItem(id: number) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: CartItemUpdateRequest) => cartApi.updateCartItem(id, payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: cartKeys.all }),
  })
}

export function useRemoveCartItem() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => cartApi.removeCartItem(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: cartKeys.all }),
  })
}
