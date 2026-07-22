import { zodResolver } from '@hookform/resolvers/zod'
import { Controller, useForm } from 'react-hook-form'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Textarea } from '@/components/ui/textarea'
import { useCategories } from '@/features/categories/hooks'
import { useCreateProduct, useUpdateProduct } from '@/features/products/hooks'
import { productSchema, type ProductFormValues } from '@/features/products/schemas'
import type { Product, ProductRequest } from '@/features/products/types'
import { colors, formStyles } from '@/lib/theme'
import { ApiError } from '@/types/api'

interface Props {
  product: Product | null
  onClose: () => void
}

export function ProductFormModal({ product, onClose }: Props) {
  const isEdit = product !== null
  const { data: categoriesPage } = useCategories({ size: 50 })
  const categories = categoriesPage?.content ?? []
  const createProduct = useCreateProduct()
  const updateProduct = useUpdateProduct(product?.id ?? -1)
  const mutation = isEdit ? updateProduct : createProduct

  const form = useForm<ProductFormValues>({
    resolver: zodResolver(productSchema),
    defaultValues: {
      name: product?.name ?? '',
      brand: product?.brand ?? '',
      categoryId: product?.category?.id ?? categories[0]?.id ?? 0,
      price: product?.price ?? 0,
      inventory: product?.inventory ?? 0,
      description: product?.description ?? '',
    },
  })

  function submit(values: ProductFormValues) {
    const payload: ProductRequest = {
      name: values.name,
      brand: values.brand ?? '',
      categoryId: values.categoryId,
      price: values.price,
      inventory: values.inventory,
      description: values.description ?? '',
    }
    mutation.mutate(payload, { onSuccess: onClose })
  }

  return (
    <div
      style={{
        position: 'fixed',
        inset: 0,
        background: colors.modalOverlay,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        zIndex: 50,
      }}
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose()
      }}
    >
      <div onClick={(e) => e.stopPropagation()} style={{ background: 'white', borderRadius: 14, padding: 32, width: 460, maxWidth: '90vw' }}>
        <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 20, marginBottom: 20 }}>
          {isEdit ? 'Editar produto' : 'Novo produto'}
        </div>
        <form onSubmit={form.handleSubmit(submit)} style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
            <Label style={formStyles.label}>Nome</Label>
            <Input style={formStyles.input} {...form.register('name')} />
            {form.formState.errors.name && <span style={formStyles.fieldError}>{form.formState.errors.name.message}</span>}
          </div>
          <div style={{ display: 'flex', gap: 12 }}>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 6, flex: 1 }}>
              <Label style={formStyles.label}>Marca</Label>
              <Input style={formStyles.input} {...form.register('brand')} />
              {form.formState.errors.brand && <span style={formStyles.fieldError}>{form.formState.errors.brand.message}</span>}
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 6, flex: 1 }}>
              <Label style={formStyles.label}>Categoria</Label>
              <Controller
                control={form.control}
                name="categoryId"
                render={({ field }) => (
                  <Select value={String(field.value)} onValueChange={(value) => field.onChange(Number(value))}>
                    <SelectTrigger style={{ ...formStyles.input, width: '100%' }}>
                      <SelectValue placeholder="Selecione" />
                    </SelectTrigger>
                    <SelectContent>
                      {categories.map((c) => (
                        <SelectItem key={c.id} value={String(c.id)}>
                          {c.name}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                )}
              />
              {form.formState.errors.categoryId && (
                <span style={formStyles.fieldError}>{form.formState.errors.categoryId.message}</span>
              )}
            </div>
          </div>
          <div style={{ display: 'flex', gap: 12 }}>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 6, flex: 1 }}>
              <Label style={formStyles.label}>Preço</Label>
              <Input type="number" step="0.01" style={formStyles.input} {...form.register('price', { valueAsNumber: true })} />
              {form.formState.errors.price && <span style={formStyles.fieldError}>{form.formState.errors.price.message}</span>}
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 6, flex: 1 }}>
              <Label style={formStyles.label}>Estoque</Label>
              <Input type="number" style={formStyles.input} {...form.register('inventory', { valueAsNumber: true })} />
              {form.formState.errors.inventory && (
                <span style={formStyles.fieldError}>{form.formState.errors.inventory.message}</span>
              )}
            </div>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
            <Label style={formStyles.label}>Descrição</Label>
            <Textarea style={{ ...formStyles.input, minHeight: 70, resize: 'vertical' }} {...form.register('description')} />
            {form.formState.errors.description && (
              <span style={formStyles.fieldError}>{form.formState.errors.description.message}</span>
            )}
          </div>
          {mutation.isError && (
            <div style={{ fontSize: 13, color: colors.danger }}>
              {mutation.error instanceof ApiError ? mutation.error.message : 'Não foi possível salvar o produto.'}
            </div>
          )}
          <div style={{ display: 'flex', gap: 10, marginTop: 8 }}>
            <Button type="submit" disabled={mutation.isPending} style={{ ...formStyles.primaryButton, flex: 1, padding: 11 }}>
              Salvar
            </Button>
            <Button
              type="button"
              variant="outline"
              onClick={onClose}
              style={{ ...formStyles.secondaryButton, padding: '11px 20px' }}
            >
              Cancelar
            </Button>
          </div>
        </form>
      </div>
    </div>
  )
}
