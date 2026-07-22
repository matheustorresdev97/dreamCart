import { createContext, useContext, useMemo, useState, type ReactNode } from 'react'

type AuthView = 'login' | 'register'

interface UiContextValue {
  authModalOpen: boolean
  authView: AuthView
  openAuthModal: (view?: AuthView) => void
  closeAuthModal: () => void
  setAuthView: (view: AuthView) => void
}

const UiContext = createContext<UiContextValue | undefined>(undefined)

export function UiProvider({ children }: { children: ReactNode }) {
  const [authModalOpen, setAuthModalOpen] = useState(false)
  const [authView, setAuthView] = useState<AuthView>('login')

  const value = useMemo<UiContextValue>(
    () => ({
      authModalOpen,
      authView,
      openAuthModal: (view: AuthView = 'login') => {
        setAuthView(view)
        setAuthModalOpen(true)
      },
      closeAuthModal: () => setAuthModalOpen(false),
      setAuthView,
    }),
    [authModalOpen, authView],
  )

  return <UiContext.Provider value={value}>{children}</UiContext.Provider>
}

export function useUi(): UiContextValue {
  const context = useContext(UiContext)
  if (!context) {
    throw new Error('useUi deve ser usado dentro de um UiProvider')
  }
  return context
}
