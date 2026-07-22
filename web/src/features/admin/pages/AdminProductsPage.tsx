import { useState } from 'react'
import { Button } from '@/components/ui/button'
import { useDeleteProduct, useProducts } from '@/features/products/hooks'
import type { Product } from '@/features/products/types'
import { colors, formatBRL, formStyles } from '@/lib/theme'
import { ProductFormModal } from '../components/ProductFormModal'

const headerCellStyle: React.CSSProperties = {
  fontSize: 11.5,
  fontWeight: 800,
  textTransform: 'uppercase',
  letterSpacing: '0.03em',
  color: colors.muted,
}

export function AdminProductsPage() {
  const { data, isLoading } = useProducts({ size: 100 })
  const deleteProduct = useDeleteProduct()
  const [modalOpen, setModalOpen] = useState(false)
  const [editingProduct, setEditingProduct] = useState<Product | null>(null)

  const products = data?.content ?? []

  function openCreate() {
    setEditingProduct(null)
    setModalOpen(true)
  }

  function openEdit(product: Product) {
    setEditingProduct(product)
    setModalOpen(true)
  }

  return (
    <div>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 18 }}>
        <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 24 }}>Produtos</div>
        <Button onClick={openCreate} style={{ ...formStyles.primaryButton, padding: '10px 18px', fontSize: 13.5 }}>
          + Novo produto
        </Button>
      </div>

      {isLoading && <div style={{ color: colors.muted, fontSize: 14 }}>Carregando...</div>}

      {!isLoading && (
        <div style={{ background: colors.card, border: `1px solid ${colors.border}`, borderRadius: 12, overflow: 'hidden' }}>
          <div
            style={{
              display: 'grid',
              gridTemplateColumns: '2fr 1fr 1.2fr 1fr 0.8fr 1fr',
              padding: '13px 20px',
              borderBottom: `1px solid ${colors.border}`,
            }}
          >
            <div style={headerCellStyle}>Nome</div>
            <div style={headerCellStyle}>Marca</div>
            <div style={headerCellStyle}>Categoria</div>
            <div style={headerCellStyle}>Preço</div>
            <div style={headerCellStyle}>Estoque</div>
            <div style={headerCellStyle}>Ações</div>
          </div>
          {products.map((p) => (
            <div
              key={p.id}
              style={{
                display: 'grid',
                gridTemplateColumns: '2fr 1fr 1.2fr 1fr 0.8fr 1fr',
                padding: '13px 20px',
                fontSize: 13.5,
                alignItems: 'center',
                borderBottom: `1px solid ${colors.borderLight}`,
              }}
            >
              <div>{p.name}</div>
              <div>{p.brand}</div>
              <div>{p.category?.name}</div>
              <div>{formatBRL(p.price)}</div>
              <div>{p.inventory}</div>
              <div style={{ display: 'flex', gap: 14 }}>
                <a
                  href="#"
                  onClick={(e) => {
                    e.preventDefault()
                    openEdit(p)
                  }}
                >
                  Editar
                </a>
                <a
                  href="#"
                  onClick={(e) => {
                    e.preventDefault()
                    if (confirm(`Excluir o produto "${p.name}"?`)) deleteProduct.mutate(p.id)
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

      {modalOpen && <ProductFormModal product={editingProduct} onClose={() => setModalOpen(false)} />}
    </div>
  )
}
