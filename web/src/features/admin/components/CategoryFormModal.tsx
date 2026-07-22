import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { useCreateCategory, useUpdateCategory } from '@/features/categories/hooks'
import { categorySchema, type CategoryFormValues } from '@/features/categories/schemas'
import type { Category } from '@/features/categories/types'
import { colors, formStyles } from '@/lib/theme'
import { ApiError } from '@/types/api'

interface Props {
  category: Category | null
  onClose: () => void
}

export function CategoryFormModal({ category, onClose }: Props) {
  const isEdit = category !== null
  const createCategory = useCreateCategory()
  const updateCategory = useUpdateCategory(category?.id ?? -1)
  const mutation = isEdit ? updateCategory : createCategory

  const form = useForm<CategoryFormValues>({
    resolver: zodResolver(categorySchema),
    defaultValues: { name: category?.name ?? '' },
  })

  function submit(values: CategoryFormValues) {
    mutation.mutate(values, { onSuccess: onClose })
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
      <div onClick={(e) => e.stopPropagation()} style={{ background: 'white', borderRadius: 14, padding: 32, width: 380, maxWidth: '90vw' }}>
        <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 20, marginBottom: 20 }}>
          {isEdit ? 'Editar categoria' : 'Nova categoria'}
        </div>
        <form onSubmit={form.handleSubmit(submit)} style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
            <Label style={formStyles.label}>Nome</Label>
            <Input style={formStyles.input} {...form.register('name')} />
            {form.formState.errors.name && (
              <span style={formStyles.fieldError}>{form.formState.errors.name.message}</span>
            )}
          </div>
          {mutation.isError && (
            <div style={{ fontSize: 13, color: colors.danger }}>
              {mutation.error instanceof ApiError ? mutation.error.message : 'Não foi possível salvar a categoria.'}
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
