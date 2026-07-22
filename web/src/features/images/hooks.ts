import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { productsKeys } from '@/features/products/hooks'
import * as imagesApi from './api'

export const imagesKeys = {
  all: ['images'] as const,
  download: (id: number) => [...imagesKeys.all, 'download', id] as const,
}

export function useDownloadImage(id: number) {
  return useQuery({
    queryKey: imagesKeys.download(id),
    queryFn: () => imagesApi.downloadImage(id),
    enabled: Number.isFinite(id),
  })
}

export function useUploadImage() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ productId, file }: { productId: number; file: File }) => imagesApi.uploadImage(productId, file),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: productsKeys.all }),
  })
}

export function useUpdateImage() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, productId, file }: { id: number; productId: number; file: File }) =>
      imagesApi.updateImage(id, productId, file),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: productsKeys.all }),
  })
}

export function useDeleteImage() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => imagesApi.deleteImage(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: productsKeys.all }),
  })
}
