import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { useAuth } from '@/features/auth/hooks'
import { useCheckout } from '@/features/checkout/hooks'
import { imageDownloadUrl } from '@/features/images/api'
import { colors, formatBRL, formStyles } from '@/lib/theme'
import { useMyCart, useRemoveCartItem, useUpdateCartItem } from '../hooks'
import type { CartItem } from '../types'

const qtyButtonStyle: React.CSSProperties = {
  width: 28,
  height: 28,
  padding: 0,
  border: `1px solid ${colors.border}`,
  background: 'none',
  color: colors.text,
  borderRadius: 6,
  fontSize: 15,
}

function CartItemRow({ item }: { item: CartItem }) {
  const updateItem = useUpdateCartItem(item.id)
  const removeItem = useRemoveCartItem()

  return (
    <div
      style={{
        display: 'flex',
        alignItems: 'center',
        gap: 16,
        background: colors.card,
        border: `1px solid ${colors.border}`,
        borderRadius: 12,
        padding: 16,
      }}
    >
      <div
        style={{
          width: 72,
          height: 72,
          flexShrink: 0,
          borderRadius: 8,
          overflow: 'hidden',
          background: item.product.imageIds.length
            ? undefined
            : `repeating-linear-gradient(135deg, ${colors.imgPlaceholderA}, ${colors.imgPlaceholderA} 8px, ${colors.imgPlaceholderB} 8px, ${colors.imgPlaceholderB} 16px)`,
        }}
      >
        {item.product.imageIds.length > 0 && (
          <img
            src={imageDownloadUrl(item.product.imageIds[0])}
            alt={item.product.name}
            style={{ width: '100%', height: '100%', objectFit: 'cover' }}
          />
        )}
      </div>
      <div style={{ flex: 1 }}>
        <div style={{ fontWeight: 700, fontSize: 15 }}>{item.product.name}</div>
        <div style={{ fontSize: 12.5, color: colors.muted }}>{item.product.brand}</div>
      </div>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
        <Button
          variant="outline"
          disabled={updateItem.isPending}
          onClick={() => {
            if (item.quantity <= 1) removeItem.mutate(item.id)
            else updateItem.mutate({ quantity: item.quantity - 1 })
          }}
          style={qtyButtonStyle}
        >
          −
        </Button>
        <div style={{ minWidth: 20, textAlign: 'center', fontSize: 14, fontWeight: 600 }}>{item.quantity}</div>
        <Button
          variant="outline"
          disabled={updateItem.isPending}
          onClick={() => updateItem.mutate({ quantity: item.quantity + 1 })}
          style={qtyButtonStyle}
        >
          +
        </Button>
      </div>
      <div style={{ width: 100, textAlign: 'right', fontWeight: 800, fontSize: 15 }}>
        {formatBRL(item.totalPrice)}
      </div>
      <a
        href="#"
        onClick={(e) => {
          e.preventDefault()
          removeItem.mutate(item.id)
        }}
        style={{ color: colors.danger, fontSize: 13 }}
      >
        Remover
      </a>
    </div>
  )
}

export function CartPage() {
  const { user } = useAuth()
  const { data: cart, isLoading } = useMyCart(user?.id)
  const checkout = useCheckout()
  const [checkoutMessage, setCheckoutMessage] = useState('')

  const items = cart?.items ?? []
  const hasItems = items.length > 0

  function submitCheckout() {
    if (!user) return
    checkout.mutate(user.id, {
      onSuccess: (order) => setCheckoutMessage(`Pedido #${order.id} criado com sucesso.`),
    })
  }

  return (
    <div style={{ maxWidth: 1000, margin: '0 auto', padding: '32px 40px 56px' }}>
      <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 26, marginBottom: 28 }}>
        Seu carrinho
      </div>

      {isLoading && <div style={{ color: colors.muted, fontSize: 14 }}>Carregando carrinho...</div>}

      {checkoutMessage && (
        <div
          style={{
            marginBottom: 20,
            padding: '12px 16px',
            borderRadius: 8,
            background: colors.card,
            border: `1px solid ${colors.border}`,
            fontSize: 13.5,
            color: colors.success,
          }}
        >
          {checkoutMessage}
        </div>
      )}

      {!isLoading && hasItems && (
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 320px', gap: 32, alignItems: 'start' }}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            {items.map((item) => (
              <CartItemRow key={item.id} item={item} />
            ))}
          </div>
          <div style={{ background: colors.card, border: `1px solid ${colors.border}`, borderRadius: 12, padding: 24 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 14, marginBottom: 10 }}>
              <span>Subtotal</span>
              <span style={{ fontWeight: 700 }}>{formatBRL(cart?.totalAmount ?? 0)}</span>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 13, color: colors.muted, marginBottom: 18 }}>
              <span>Frete</span>
              <span>Grátis</span>
            </div>
            <Button
              onClick={submitCheckout}
              disabled={checkout.isPending}
              style={{ ...formStyles.primaryButton, width: '100%', padding: 13, fontSize: 14.5 }}
            >
              {checkout.isPending ? 'Finalizando...' : 'Finalizar compra'}
            </Button>
            {checkout.isError && (
              <div style={{ marginTop: 12, fontSize: 13, color: colors.danger }}>
                Não foi possível finalizar a compra.
              </div>
            )}
          </div>
        </div>
      )}

      {!isLoading && !hasItems && (
        <div style={{ textAlign: 'center', padding: '60px 0', color: colors.muted }}>
          <div style={{ fontSize: 15, marginBottom: 14 }}>Seu carrinho está vazio.</div>
          <Link to="/" style={{ color: colors.accent }}>
            Ver catálogo
          </Link>
        </div>
      )}
    </div>
  )
}
