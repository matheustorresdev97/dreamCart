import { apiBaseUrl, apiClient } from '@/lib/api-client'
import type { ProductImage } from './types'

export function imageDownloadUrl(id: number) {
  return `${apiBaseUrl}/api/images/${id}/download`
}

export function uploadImage(productId: number, file: File) {
  const formData = new FormData()
  formData.append('productId', String(productId))
  formData.append('file', file)
  return apiClient.post<ProductImage>('/api/images', formData, { isFormData: true })
}

export function updateImage(id: number, productId: number, file: File) {
  const formData = new FormData()
  formData.append('productId', String(productId))
  formData.append('file', file)
  return apiClient.put<ProductImage>(`/api/images/${id}`, formData, { isFormData: true })
}

export function deleteImage(id: number) {
  return apiClient.delete<void>(`/api/images/${id}`)
}

export function downloadImage(id: number) {
  return apiClient.get<Blob>(`/api/images/${id}/download`)
}
