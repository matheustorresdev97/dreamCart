import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { useOrders, useUpdateOrderStatus } from '@/features/orders/hooks'
import type { Order, OrderStatus } from '@/features/orders/types'
import { colors, formatBRL } from '@/lib/theme'

const headerCellStyle: React.CSSProperties = {
  fontSize: 11.5,
  fontWeight: 800,
  textTransform: 'uppercase',
  letterSpacing: '0.03em',
  color: colors.muted,
}

const STATUS_OPTIONS: { value: OrderStatus; label: string }[] = [
  { value: 'PENDING', label: 'Pendente' },
  { value: 'PROCESSING', label: 'Processando' },
  { value: 'SHIPPED', label: 'Enviado' },
  { value: 'DELIVERED', label: 'Entregue' },
  { value: 'CANCELLED', label: 'Cancelado' },
]

function OrderStatusSelect({ order }: { order: Order }) {
  const updateStatus = useUpdateOrderStatus(order.id)
  return (
    <Select
      value={order.orderStatus}
      disabled={updateStatus.isPending}
      onValueChange={(value) => updateStatus.mutate({ status: value as OrderStatus })}
    >
      <SelectTrigger style={{ padding: '6px 10px', border: `1px solid ${colors.border}`, borderRadius: 6, fontSize: 12.5, height: 'auto' }}>
        <SelectValue />
      </SelectTrigger>
      <SelectContent>
        {STATUS_OPTIONS.map((opt) => (
          <SelectItem key={opt.value} value={opt.value}>
            {opt.label}
          </SelectItem>
        ))}
      </SelectContent>
    </Select>
  )
}

export function AdminOrdersPage() {
  const { data, isLoading } = useOrders({ size: 100 })
  const orders = data?.content ?? []

  return (
    <div>
      <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 24, marginBottom: 18 }}>Pedidos</div>

      {isLoading && <div style={{ color: colors.muted, fontSize: 14 }}>Carregando...</div>}

      {!isLoading && (
        <div style={{ background: colors.card, border: `1px solid ${colors.border}`, borderRadius: 12, overflow: 'hidden' }}>
          <div
            style={{
              display: 'grid',
              gridTemplateColumns: '0.6fr 1.3fr 1fr 1fr 1fr',
              padding: '13px 20px',
              borderBottom: `1px solid ${colors.border}`,
            }}
          >
            <div style={headerCellStyle}>ID</div>
            <div style={headerCellStyle}>Cliente</div>
            <div style={headerCellStyle}>Data</div>
            <div style={headerCellStyle}>Total</div>
            <div style={headerCellStyle}>Status</div>
          </div>
          {orders.map((o) => (
            <div
              key={o.id}
              style={{
                display: 'grid',
                gridTemplateColumns: '0.6fr 1.3fr 1fr 1fr 1fr',
                padding: '13px 20px',
                fontSize: 13.5,
                alignItems: 'center',
                borderBottom: `1px solid ${colors.borderLight}`,
              }}
            >
              <div>#{o.id}</div>
              <div>{`${o.user.firstName} ${o.user.lastName}`.trim()}</div>
              <div>{o.orderDate}</div>
              <div>{formatBRL(o.totalAmount)}</div>
              <OrderStatusSelect order={o} />
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
