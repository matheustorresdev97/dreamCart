import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { useUi } from '@/app/ui-context'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { colors, formStyles } from '@/lib/theme'
import { ApiError } from '@/types/api'
import { useLogin, useRegister } from '../hooks'
import { loginSchema, registerSchema, type LoginFormValues, type RegisterFormValues } from '../schemas'

export function AuthModal() {
  const { authModalOpen, authView, setAuthView, closeAuthModal } = useUi()
  const login = useLogin()
  const register = useRegister()

  const loginForm = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
    defaultValues: { email: '', password: '' },
  })
  const registerForm = useForm<RegisterFormValues>({
    resolver: zodResolver(registerSchema),
    defaultValues: { firstName: '', lastName: '', email: '', password: '' },
  })

  if (!authModalOpen) return null

  function submitLogin(values: LoginFormValues) {
    login.mutate(values, { onSuccess: () => closeAuthModal() })
  }

  function submitRegister(values: RegisterFormValues) {
    register.mutate(values, {
      onSuccess: () => {
        login.mutate({ email: values.email, password: values.password }, { onSuccess: () => closeAuthModal() })
      },
    })
  }

  return (
    <div
      style={{
        position: 'fixed',
        inset: 0,
        background: colors.modalOverlay,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        zIndex: 60,
      }}
      onClick={(e) => {
        if (e.target === e.currentTarget) closeAuthModal()
      }}
    >
      <div
        onClick={(e) => e.stopPropagation()}
        style={{ background: 'white', borderRadius: 14, padding: 36, width: 400, maxWidth: '90vw' }}
      >
        {authView === 'login' ? (
          <>
            <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 24, marginBottom: 6 }}>
              Entrar
            </div>
            <div style={{ fontSize: 13.5, color: colors.muted, marginBottom: 24 }}>Acesse sua conta dreamCart</div>
            <form onSubmit={loginForm.handleSubmit(submitLogin)} style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                <Label style={formStyles.label}>E-mail</Label>
                <Input
                  type="email"
                  placeholder="voce@email.com"
                  style={formStyles.input}
                  {...loginForm.register('email')}
                />
                {loginForm.formState.errors.email && (
                  <span style={formStyles.fieldError}>{loginForm.formState.errors.email.message}</span>
                )}
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                <Label style={formStyles.label}>Senha</Label>
                <Input
                  type="password"
                  placeholder="••••••••"
                  style={formStyles.input}
                  {...loginForm.register('password')}
                />
                {loginForm.formState.errors.password && (
                  <span style={formStyles.fieldError}>{loginForm.formState.errors.password.message}</span>
                )}
              </div>
              {login.isError && (
                <div style={{ fontSize: 13, color: colors.danger }}>
                  {login.error instanceof ApiError ? login.error.message : 'Não foi possível entrar.'}
                </div>
              )}
              <Button type="submit" disabled={login.isPending} style={{ ...formStyles.primaryButton, marginTop: 6, padding: 12 }}>
                {login.isPending ? 'Entrando...' : 'Entrar'}
              </Button>
            </form>
            <div style={{ marginTop: 16, fontSize: 13, color: colors.muted }}>
              Não tem conta?{' '}
              <a
                href="#"
                onClick={(e) => {
                  e.preventDefault()
                  setAuthView('register')
                }}
              >
                Cadastre-se
              </a>
            </div>
          </>
        ) : (
          <>
            <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 24, marginBottom: 6 }}>
              Criar conta
            </div>
            <div style={{ fontSize: 13.5, color: colors.muted, marginBottom: 24 }}>Leva menos de um minuto</div>
            <form
              onSubmit={registerForm.handleSubmit(submitRegister)}
              style={{ display: 'flex', flexDirection: 'column', gap: 14 }}
            >
              <div style={{ display: 'flex', gap: 12 }}>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 6, flex: 1 }}>
                  <Label style={formStyles.label}>Nome</Label>
                  <Input style={formStyles.input} {...registerForm.register('firstName')} />
                  {registerForm.formState.errors.firstName && (
                    <span style={formStyles.fieldError}>{registerForm.formState.errors.firstName.message}</span>
                  )}
                </div>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 6, flex: 1 }}>
                  <Label style={formStyles.label}>Sobrenome</Label>
                  <Input style={formStyles.input} {...registerForm.register('lastName')} />
                  {registerForm.formState.errors.lastName && (
                    <span style={formStyles.fieldError}>{registerForm.formState.errors.lastName.message}</span>
                  )}
                </div>
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                <Label style={formStyles.label}>E-mail</Label>
                <Input type="email" style={formStyles.input} {...registerForm.register('email')} />
                {registerForm.formState.errors.email && (
                  <span style={formStyles.fieldError}>{registerForm.formState.errors.email.message}</span>
                )}
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                <Label style={formStyles.label}>Senha</Label>
                <Input type="password" style={formStyles.input} {...registerForm.register('password')} />
                {registerForm.formState.errors.password && (
                  <span style={formStyles.fieldError}>{registerForm.formState.errors.password.message}</span>
                )}
              </div>
              {(register.isError || login.isError) && (
                <div style={{ fontSize: 13, color: colors.danger }}>
                  {register.error instanceof ApiError ? register.error.message : 'Não foi possível criar a conta.'}
                </div>
              )}
              <Button
                type="submit"
                disabled={register.isPending || login.isPending}
                style={{ ...formStyles.primaryButton, marginTop: 6, padding: 12 }}
              >
                {register.isPending || login.isPending ? 'Criando...' : 'Criar conta'}
              </Button>
            </form>
            <div style={{ marginTop: 16, fontSize: 13, color: colors.muted }}>
              Já tem conta?{' '}
              <a
                href="#"
                onClick={(e) => {
                  e.preventDefault()
                  setAuthView('login')
                }}
              >
                Entrar
              </a>
            </div>
          </>
        )}
        <Button
          variant="outline"
          onClick={closeAuthModal}
          style={{ ...formStyles.secondaryButton, marginTop: 18, width: '100%', padding: 9, fontSize: 13 }}
        >
          Fechar
        </Button>
      </div>
    </div>
  )
}
