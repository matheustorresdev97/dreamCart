import { apiClient, pageableQuery } from '@/lib/api-client'
import { ApiError, type Page, type Pageable } from '@/types/api'
import type { Cart, CartItem, CartItemRequest, CartItemUpdateRequest, CartRequest } from './types'

export function listCarts(pageable?: Pageable) {
  return apiClient.get<Page<Cart>>(`/api/carts${pageableQuery(pageable)}`)
}

export function getCart(id: number) {
  return apiClient.get<Cart>(`/api/carts/${id}`)
}

export function getCartByUserId(userId: number) {
  return apiClient.get<Cart>(`/api/carts/user/${userId}`)
}

export function createCart(payload: CartRequest) {
  return apiClient.post<Cart>('/api/carts', payload)
}

export async function getOrCreateCartByUserId(userId: number): Promise<Cart> {
  try {
    return await getCartByUserId(userId)
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) {
      return createCart({ userId })
    }
    throw error
  }
}

export function deleteCart(id: number) {
  return apiClient.delete<void>(`/api/carts/${id}`)
}

export function listCartItems(pageable?: Pageable) {
  return apiClient.get<Page<CartItem>>(`/api/cart-items${pageableQuery(pageable)}`)
}

export function getCartItem(id: number) {
  return apiClient.get<CartItem>(`/api/cart-items/${id}`)
}

export function addCartItem(payload: CartItemRequest) {
  return apiClient.post<CartItem>('/api/cart-items', payload)
}

export function updateCartItem(id: number, payload: CartItemUpdateRequest) {
  return apiClient.put<CartItem>(`/api/cart-items/${id}`, payload)
}

export function removeCartItem(id: number) {
  return apiClient.delete<void>(`/api/cart-items/${id}`)
}
