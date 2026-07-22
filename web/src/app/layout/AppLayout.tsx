import { Outlet } from 'react-router-dom'
import { AuthModal } from '@/features/auth/components/AuthModal'
import { colors } from '@/lib/theme'
import { Header } from './Header'

export function AppLayout() {
  return (
    <div
      style={{
        minHeight: '100vh',
        background: colors.bg,
        color: colors.text,
        fontFamily: "'Manrope',sans-serif",
      }}
    >
      <Header />
      <Outlet />
      <AuthModal />
    </div>
  )
}
