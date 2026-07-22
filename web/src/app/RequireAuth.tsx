import { useEffect } from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '@/features/auth/hooks'
import { useUi } from '@/app/ui-context'

export function RequireAuth({ children, adminOnly = false }: { children: React.ReactNode; adminOnly?: boolean }) {
  const { user, isAuthenticated } = useAuth()
  const { openAuthModal } = useUi()
  const isAdmin = user?.roles.includes('ADMIN') ?? false

  useEffect(() => {
    if (!isAuthenticated) openAuthModal('login')
  }, [isAuthenticated, openAuthModal])

  if (!isAuthenticated) return <Navigate to="/" replace />
  if (adminOnly && !isAdmin) return <Navigate to="/" replace />

  return <>{children}</>
}
