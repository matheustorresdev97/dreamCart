import { NavLink, Outlet } from 'react-router-dom'
import { colors } from '@/lib/theme'

const tabs = [
  { to: '/admin', label: 'Visão geral', end: true },
  { to: '/admin/produtos', label: 'Produtos' },
  { to: '/admin/categorias', label: 'Categorias' },
  { to: '/admin/pedidos', label: 'Pedidos' },
  { to: '/admin/usuarios', label: 'Usuários' },
]

function tabStyle(active: boolean): React.CSSProperties {
  return {
    textAlign: 'left',
    padding: '11px 16px',
    border: 'none',
    borderRadius: 8,
    background: active ? colors.accentBadgeBg : 'none',
    color: active ? colors.accentBadgeText : colors.text,
    fontWeight: active ? 700 : 500,
    fontSize: 14,
    cursor: 'pointer',
    textDecoration: 'none',
    display: 'block',
  }
}

export function AdminLayout() {
  return (
    <div style={{ maxWidth: 1360, margin: '0 auto', padding: '0 40px 56px', display: 'grid', gridTemplateColumns: '220px 1fr', gap: 36 }}>
      <div style={{ paddingTop: 28, display: 'flex', flexDirection: 'column', gap: 4 }}>
        {tabs.map((tab) => (
          <NavLink key={tab.to} to={tab.to} end={tab.end} style={({ isActive }) => tabStyle(isActive)}>
            {tab.label}
          </NavLink>
        ))}
      </div>
      <div style={{ paddingTop: 28 }}>
        <Outlet />
      </div>
    </div>
  )
}
