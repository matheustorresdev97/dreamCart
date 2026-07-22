import { useMutation, useQueryClient } from '@tanstack/react-query'
import { cartKeys } from '@/features/cart/hooks'
import { ordersKeys } from '@/features/orders/hooks'
import * as checkoutApi from './api'

export function useCheckout() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (userId: number) => checkoutApi.checkout(userId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: cartKeys.all })
      queryClient.invalidateQueries({ queryKey: ordersKeys.all })
    },
  })
}
