import { useState } from 'react'
import { Button } from '@/components/ui/button'
import { useCategories, useDeleteCategory } from '@/features/categories/hooks'
import type { Category } from '@/features/categories/types'
import { useProductsByCategory } from '@/features/products/hooks'
import { colors, formStyles } from '@/lib/theme'
import { CategoryFormModal } from '../components/CategoryFormModal'

const headerCellStyle: React.CSSProperties = {
  fontSize: 11.5,
  fontWeight: 800,
  textTransform: 'uppercase',
  letterSpacing: '0.03em',
  color: colors.muted,
}

function ProductCount({ categoryId }: { categoryId: number }) {
  const { data } = useProductsByCategory(categoryId, { size: 1 })
  return <div>{data?.page.totalElements ?? '—'}</div>
}

export function AdminCategoriesPage() {
  const { data, isLoading } = useCategories({ size: 100 })
  const deleteCategory = useDeleteCategory()
  const [modalOpen, setModalOpen] = useState(false)
  const [editingCategory, setEditingCategory] = useState<Category | null>(null)

  const categories = data?.content ?? []

  function openCreate() {
    setEditingCategory(null)
    setModalOpen(true)
  }

  function openEdit(category: Category) {
    setEditingCategory(category)
    setModalOpen(true)
  }

  return (
    <div>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 18 }}>
        <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 24 }}>Categorias</div>
        <Button onClick={openCreate} style={{ ...formStyles.primaryButton, padding: '10px 18px', fontSize: 13.5 }}>
          + Nova categoria
        </Button>
      </div>

      {isLoading && <div style={{ color: colors.muted, fontSize: 14 }}>Carregando...</div>}

      {!isLoading && (
        <div style={{ background: colors.card, border: `1px solid ${colors.border}`, borderRadius: 12, overflow: 'hidden' }}>
          <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr 1fr', padding: '13px 20px', borderBottom: `1px solid ${colors.border}` }}>
            <div style={headerCellStyle}>Nome</div>
            <div style={headerCellStyle}>Produtos</div>
            <div style={headerCellStyle}>Ações</div>
          </div>
          {categories.map((c) => (
            <div
              key={c.id}
              style={{
                display: 'grid',
                gridTemplateColumns: '2fr 1fr 1fr',
                padding: '13px 20px',
                fontSize: 13.5,
                alignItems: 'center',
                borderBottom: `1px solid ${colors.borderLight}`,
              }}
            >
              <div>{c.name}</div>
              <ProductCount categoryId={c.id} />
              <div style={{ display: 'flex', gap: 14 }}>
                <a
                  href="#"
                  onClick={(e) => {
                    e.preventDefault()
                    openEdit(c)
                  }}
                >
                  Editar
                </a>
                <a
                  href="#"
                  onClick={(e) => {
                    e.preventDefault()
                    if (confirm(`Excluir a categoria "${c.name}"?`)) deleteCategory.mutate(c.id)
                  }}
                  style={{ color: colors.danger }}
                >
                  Excluir
                </a>
              </div>
            </div>
          ))}
        </div>
      )}

      {modalOpen && <CategoryFormModal category={editingCategory} onClose={() => setModalOpen(false)} />}
    </div>
  )
}
