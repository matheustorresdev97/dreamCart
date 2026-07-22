import type { Product } from '@/features/products/types'

export interface ProductImage {
  id: number
  product: Product
  fileName: string
  fileType: string
  downloadUrl: string
}
