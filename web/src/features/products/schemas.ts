import { z } from 'zod'

export const productSchema = z.object({
  name: z.string().min(1, 'Nome é obrigatório').max(100, 'Máximo de 100 caracteres'),
  brand: z.string().max(500, 'Máximo de 500 caracteres').optional(),
  categoryId: z.number().int().positive('Categoria é obrigatória'),
  price: z.number().positive('Preço é obrigatório e deve ser maior que zero'),
  inventory: z.number().int().min(0, 'Estoque não pode ser negativo'),
  description: z.string().max(500, 'Máximo de 500 caracteres').optional(),
})
export type ProductFormValues = z.infer<typeof productSchema>
