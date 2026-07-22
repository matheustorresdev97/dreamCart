import { useState, type CSSProperties } from 'react'
import { Link, useLocation, useNavigate, useSearchParams } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { useAuth, useLogout } from '@/features/auth/hooks'
import { useMyCart } from '@/features/cart/hooks'
import { useUser } from '@/features/users/hooks'
import { useUi } from '@/app/ui-context'
import { colors, formStyles } from '@/lib/theme'

function navStyle(active: boolean): CSSProperties {
  return {
    fontSize: 14,
    fontWeight: active ? 700 : 500,
    color: active ? 'white' : colors.navyLinkMuted,
    borderBottom: active ? `2px solid ${colors.accent}` : 'none',
    paddingBottom: 4,
  }
}

export function Header() {
  const location = useLocation()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const { user, isAuthenticated } = useAuth()
  const logout = useLogout()
  const { openAuthModal } = useUi()
  const { data: profile } = useUser(user?.id ?? Number.NaN)
  const { data: cart } = useMyCart(user?.id)
  const [searchTerm, setSearchTerm] = useState(searchParams.get('q') ?? '')

  const isAdmin = user?.roles.includes('ADMIN') ?? false
  const cartCount = cart?.items.reduce((sum, item) => sum + item.quantity, 0) ?? 0

  function submitSearch(term: string) {
    setSearchTerm(term)
    const params = new URLSearchParams()
    if (term.trim()) params.set('q', term.trim())
    navigate({ pathname: '/', search: params.toString() })
  }

  return (
    <div style={{ position: 'sticky', top: 0, zIndex: 20, background: colors.navy, color: 'white' }}>
      <div
        style={{
          maxWidth: 1360,
          margin: '0 auto',
          display: 'flex',
          alignItems: 'center',
          gap: 32,
          padding: '0 40px',
          height: 68,
        }}
      >
        <Link
          to="/"
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: 8,
            fontFamily: "'Space Grotesk',sans-serif",
            fontWeight: 700,
            fontSize: 19,
            flexShrink: 0,
            color: 'white',
          }}
        >
          <div style={{ width: 24, height: 24, borderRadius: 6, background: colors.accent }} />
          dreamCart
        </Link>
        <div style={{ flex: 1, maxWidth: 520 }}>
          <Input
            value={searchTerm}
            onChange={(e) => submitSearch(e.target.value)}
            placeholder="Buscar produtos, marcas..."
            style={{
              width: '100%',
              height: 'auto',
              padding: '10px 16px',
              borderRadius: 20,
              border: 'none',
              fontSize: 14,
              background: colors.navyMuted,
              color: 'white',
            }}
          />
        </div>
        <nav style={{ display: 'flex', gap: 24, marginLeft: 'auto' }}>
          <Link to="/" style={navStyle(location.pathname === '/')}>
            Catálogo
          </Link>
          <Link to="/carrinho" style={navStyle(location.pathname === '/carrinho')}>
            Carrinho
            {cartCount > 0 && (
              <span
                style={{
                  background: colors.accent,
                  color: colors.accentText,
                  fontSize: 10.5,
                  fontWeight: 800,
                  padding: '1px 6px',
                  borderRadius: 10,
                  marginLeft: 6,
                }}
              >
                {cartCount}
              </span>
            )}
          </Link>
          {isAuthenticated && (
            <Link to="/perfil" style={navStyle(location.pathname === '/perfil')}>
              Perfil
            </Link>
          )}
          {isAdmin && (
            <Link to="/admin" style={navStyle(location.pathname.startsWith('/admin'))}>
              Admin
            </Link>
          )}
        </nav>
        {isAuthenticated ? (
          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: 14,
              paddingLeft: 14,
              borderLeft: `1px solid ${colors.navyBorder}`,
            }}
          >
            <div style={{ textAlign: 'right' }}>
              <div style={{ fontSize: 13, fontWeight: 700 }}>
                {profile ? `${profile.firstName} ${profile.lastName}`.trim() : user?.email}
              </div>
              <div style={{ fontSize: 11, opacity: 0.6 }}>{isAdmin ? 'Admin' : 'Cliente'}</div>
            </div>
            <Button
              variant="outline"
              onClick={logout}
              style={{
                padding: '7px 14px',
                border: `1px solid ${colors.navyBorderSoft}`,
                background: 'transparent',
                color: 'white',
                borderRadius: 6,
                fontSize: 12.5,
              }}
            >
              Sair
            </Button>
          </div>
        ) : (
          <div style={{ paddingLeft: 14, borderLeft: `1px solid ${colors.navyBorder}` }}>
            <Button
              onClick={() => openAuthModal('login')}
              style={{ ...formStyles.primaryButton, padding: '8px 18px', fontSize: 13 }}
            >
              Entrar
            </Button>
          </div>
        )}
      </div>
    </div>
  )
}
