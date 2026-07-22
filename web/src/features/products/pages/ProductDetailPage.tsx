import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { useAuth } from '@/features/auth/hooks'
import { useAddCartItem, useMyCart } from '@/features/cart/hooks'
import { imageDownloadUrl } from '@/features/images/api'
import { useUi } from '@/app/ui-context'
import { colors, formatBRL, formStyles } from '@/lib/theme'
import { useProduct } from '../hooks'

export function ProductDetailPage() {
  const { id } = useParams()
  const productId = Number(id)
  const navigate = useNavigate()
  const { user, isAuthenticated } = useAuth()
  const { openAuthModal } = useUi()
  const isAdmin = user?.roles.includes('ADMIN') ?? false

  const { data: product, isLoading } = useProduct(productId)
  const { data: cart } = useMyCart(user?.id)
  const addCartItem = useAddCartItem()

  const [addedMessage, setAddedMessage] = useState('')

  if (isLoading) {
    return <div style={{ maxWidth: 1200, margin: '0 auto', padding: '32px 40px' }}>Carregando produto...</div>
  }

  if (!product) {
    return (
      <div style={{ maxWidth: 1200, margin: '0 auto', padding: '32px 40px' }}>
        Produto não encontrado.{' '}
        <Link to="/" style={{ color: colors.accent }}>
          Voltar ao catálogo
        </Link>
      </div>
    )
  }

  function handleAddToCart() {
    if (!isAuthenticated) {
      openAuthModal('login')
      return
    }
    if (!cart) return
    addCartItem.mutate(
      { cartId: cart.id, productId, quantity: 1 },
      { onSuccess: () => setAddedMessage('Adicionado ao carrinho.') },
    )
  }

  return (
    <div style={{ maxWidth: 1200, margin: '0 auto', padding: '32px 40px 56px' }}>
      <a
        href="#"
        onClick={(e) => {
          e.preventDefault()
          navigate(-1)
        }}
        style={{ fontSize: 13.5, color: colors.muted }}
      >
        ← Voltar ao catálogo
      </a>
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 56, marginTop: 20 }}>
        <div
          style={{
            aspectRatio: '1/1',
            background: product.imageIds.length
              ? undefined
              : `repeating-linear-gradient(135deg, ${colors.imgPlaceholderA}, ${colors.imgPlaceholderA} 12px, ${colors.imgPlaceholderB} 12px, ${colors.imgPlaceholderB} 24px)`,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            fontFamily: 'monospace',
            fontSize: 12,
            color: colors.muted,
            borderRadius: 12,
            overflow: 'hidden',
          }}
        >
          {product.imageIds.length > 0 && (
            <img
              src={imageDownloadUrl(product.imageIds[0])}
              alt={product.name}
              style={{ width: '100%', height: '100%', objectFit: 'cover' }}
            />
          )}
        </div>
        <div>
          <div
            style={{
              fontSize: 12,
              fontWeight: 700,
              letterSpacing: '0.04em',
              color: colors.accent,
              textTransform: 'uppercase',
            }}
          >
            {product.category?.name}
          </div>
          <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 32, margin: '8px 0 4px' }}>
            {product.name}
          </div>
          <div style={{ fontSize: 14, color: colors.muted, marginBottom: 20 }}>{product.brand}</div>
          <div style={{ fontSize: 30, fontWeight: 800, marginBottom: 20 }}>{formatBRL(product.price)}</div>
          <div style={{ fontSize: 15, lineHeight: 1.7, color: colors.mutedText, marginBottom: 24 }}>
            {product.description}
          </div>
          <div style={{ fontSize: 13.5, color: colors.muted, marginBottom: 20 }}>
            Estoque disponível: {product.inventory} unidades
          </div>
          <div style={{ display: 'flex', gap: 12 }}>
            <Button
              onClick={handleAddToCart}
              disabled={addCartItem.isPending}
              style={{ ...formStyles.primaryButton, padding: '13px 26px', fontSize: 14.5 }}
            >
              Adicionar ao carrinho
            </Button>
            {isAdmin && (
              <Button
                variant="outline"
                onClick={() => navigate('/admin/produtos')}
                style={{ padding: '13px 20px', border: `1px solid ${colors.border}`, background: 'none', fontSize: 13.5, fontWeight: 600 }}
              >
                Editar no admin
              </Button>
            )}
          </div>
          {addedMessage && <div style={{ marginTop: 14, fontSize: 13, color: colors.success }}>{addedMessage}</div>}
          {!isAuthenticated && (
            <div style={{ marginTop: 14, fontSize: 13, color: colors.accent }}>
              Faça{' '}
              <a
                href="#"
                onClick={(e) => {
                  e.preventDefault()
                  openAuthModal('login')
                }}
              >
                login
              </a>{' '}
              para adicionar ao carrinho.
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
