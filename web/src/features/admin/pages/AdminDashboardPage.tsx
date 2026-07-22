import { useCategories } from '@/features/categories/hooks'
import { useOrders } from '@/features/orders/hooks'
import { useProducts } from '@/features/products/hooks'
import { useUsers } from '@/features/users/hooks'
import { colors } from '@/lib/theme'

function StatCard({ label, value }: { label: string; value: number | undefined }) {
  return (
    <div style={{ background: colors.card, border: `1px solid ${colors.border}`, borderRadius: 12, padding: 22 }}>
      <div style={{ fontSize: 12, color: colors.muted, textTransform: 'uppercase', letterSpacing: '0.03em' }}>{label}</div>
      <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 32, marginTop: 6, color: colors.accent }}>
        {value ?? '—'}
      </div>
    </div>
  )
}

export function AdminDashboardPage() {
  const { data: products } = useProducts({ size: 1 })
  const { data: categories } = useCategories({ size: 1 })
  const { data: orders } = useOrders({ size: 1 })
  const { data: users } = useUsers({ size: 1 })

  return (
    <div>
      <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 24, marginBottom: 20 }}>
        Visão geral
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4,1fr)', gap: 16 }}>
        <StatCard label="Produtos" value={products?.page.totalElements} />
        <StatCard label="Categorias" value={categories?.page.totalElements} />
        <StatCard label="Pedidos" value={orders?.page.totalElements} />
        <StatCard label="Usuários" value={users?.page.totalElements} />
      </div>
    </div>
  )
}
