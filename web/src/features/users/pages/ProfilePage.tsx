import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { useAuth } from '@/features/auth/hooks'
import { useOrdersByUserId } from '@/features/orders/hooks'
import { ApiError } from '@/types/api'
import { colors, formatBRL, formStyles, statusColors, statusLabels } from '@/lib/theme'
import { useUpdateUser, useUpdateUserPassword, useUser } from '../hooks'
import {
  passwordUpdateSchema,
  profileSchema,
  type PasswordUpdateFormValues,
  type ProfileFormValues,
} from '../schemas'

const cardStyle: React.CSSProperties = {
  background: colors.card,
  border: `1px solid ${colors.border}`,
  borderRadius: 12,
  padding: 26,
}

export function ProfilePage() {
  const { user } = useAuth()
  const userId = user?.id ?? Number.NaN
  const { data: profile } = useUser(userId)
  const updateUser = useUpdateUser(userId)
  const updatePassword = useUpdateUserPassword(userId)
  const { data: ordersPage } = useOrdersByUserId(userId)

  const [profileSaved, setProfileSaved] = useState(false)
  const [passwordSaved, setPasswordSaved] = useState(false)

  const profileForm = useForm<ProfileFormValues>({
    resolver: zodResolver(profileSchema),
    values: profile ? { firstName: profile.firstName, lastName: profile.lastName, email: profile.email } : undefined,
  })

  const passwordForm = useForm<PasswordUpdateFormValues>({
    resolver: zodResolver(passwordUpdateSchema),
    defaultValues: { currentPassword: '', newPassword: '' },
  })

  const orders = ordersPage?.content ?? []

  function submitProfile(values: ProfileFormValues) {
    setProfileSaved(false)
    updateUser.mutate(values, { onSuccess: () => setProfileSaved(true) })
  }

  function submitPasswordChange(values: PasswordUpdateFormValues) {
    setPasswordSaved(false)
    updatePassword.mutate(values, {
      onSuccess: () => {
        setPasswordSaved(true)
        passwordForm.reset()
      },
    })
  }

  return (
    <div style={{ maxWidth: 1200, margin: '0 auto', padding: '32px 40px 56px' }}>
      <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 26, marginBottom: 28 }}>
        Perfil
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24, alignItems: 'start' }}>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
          <div style={cardStyle}>
            <div style={{ fontWeight: 700, fontSize: 15.5, marginBottom: 18 }}>Meus dados</div>
            <form onSubmit={profileForm.handleSubmit(submitProfile)} style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
              <div style={{ display: 'flex', gap: 12 }}>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 6, flex: 1 }}>
                  <Label style={formStyles.label}>Nome</Label>
                  <Input style={formStyles.input} {...profileForm.register('firstName')} />
                  {profileForm.formState.errors.firstName && (
                    <span style={formStyles.fieldError}>{profileForm.formState.errors.firstName.message}</span>
                  )}
                </div>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 6, flex: 1 }}>
                  <Label style={formStyles.label}>Sobrenome</Label>
                  <Input style={formStyles.input} {...profileForm.register('lastName')} />
                  {profileForm.formState.errors.lastName && (
                    <span style={formStyles.fieldError}>{profileForm.formState.errors.lastName.message}</span>
                  )}
                </div>
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                <Label style={formStyles.label}>E-mail</Label>
                <Input type="email" style={formStyles.input} {...profileForm.register('email')} />
                {profileForm.formState.errors.email && (
                  <span style={formStyles.fieldError}>{profileForm.formState.errors.email.message}</span>
                )}
              </div>
              <Button
                type="submit"
                disabled={updateUser.isPending}
                style={{ ...formStyles.primaryButton, alignSelf: 'flex-start', marginTop: 6, padding: '10px 20px', fontSize: 13.5 }}
              >
                Salvar alterações
              </Button>
              {profileSaved && <div style={{ fontSize: 13, color: colors.success }}>Dados atualizados.</div>}
              {updateUser.isError && (
                <div style={{ fontSize: 13, color: colors.danger }}>
                  {updateUser.error instanceof ApiError ? updateUser.error.message : 'Não foi possível salvar.'}
                </div>
              )}
            </form>
          </div>
          <div style={cardStyle}>
            <div style={{ fontWeight: 700, fontSize: 15.5, marginBottom: 18 }}>Alterar senha</div>
            <form
              onSubmit={passwordForm.handleSubmit(submitPasswordChange)}
              style={{ display: 'flex', flexDirection: 'column', gap: 14 }}
            >
              <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                <Label style={formStyles.label}>Senha atual</Label>
                <Input type="password" style={formStyles.input} {...passwordForm.register('currentPassword')} />
                {passwordForm.formState.errors.currentPassword && (
                  <span style={formStyles.fieldError}>{passwordForm.formState.errors.currentPassword.message}</span>
                )}
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                <Label style={formStyles.label}>Nova senha</Label>
                <Input type="password" style={formStyles.input} {...passwordForm.register('newPassword')} />
                {passwordForm.formState.errors.newPassword && (
                  <span style={formStyles.fieldError}>{passwordForm.formState.errors.newPassword.message}</span>
                )}
              </div>
              <Button
                type="submit"
                variant="outline"
                disabled={updatePassword.isPending}
                style={{
                  ...formStyles.secondaryButton,
                  alignSelf: 'flex-start',
                  marginTop: 6,
                  padding: '10px 20px',
                  border: `1px solid ${colors.navy}`,
                  fontWeight: 700,
                  fontSize: 13.5,
                }}
              >
                Atualizar senha
              </Button>
              {updatePassword.isError && (
                <div style={{ fontSize: 13, color: colors.danger }}>
                  {updatePassword.error instanceof ApiError ? updatePassword.error.message : 'Não foi possível alterar a senha.'}
                </div>
              )}
              {passwordSaved && <div style={{ fontSize: 13, color: colors.success }}>Senha alterada.</div>}
            </form>
          </div>
        </div>
        <div style={cardStyle}>
          <div style={{ fontWeight: 700, fontSize: 15.5, marginBottom: 18 }}>Meus pedidos</div>
          {orders.length === 0 && <div style={{ fontSize: 13.5, color: colors.muted }}>Nenhum pedido ainda.</div>}
          {orders.length > 0 && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              {orders.map((o) => (
                <div
                  key={o.id}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    padding: '14px 0',
                    borderBottom: `1px solid ${colors.borderLight}`,
                  }}
                >
                  <div>
                    <div style={{ fontSize: 14, fontWeight: 700 }}>Pedido #{o.id}</div>
                    <div style={{ fontSize: 12.5, color: colors.muted }}>
                      {o.orderDate} · {o.items.length} item(ns)
                    </div>
                  </div>
                  <div style={{ textAlign: 'right' }}>
                    <div style={{ fontSize: 14, fontWeight: 800 }}>{formatBRL(o.totalAmount)}</div>
                    <div style={{ fontSize: 11, fontWeight: 800, color: statusColors[o.orderStatus] }}>
                      {statusLabels[o.orderStatus]}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
