import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { useCreateUser } from '@/features/users/hooks'
import { userCreateSchema, type UserCreateFormValues } from '@/features/users/schemas'
import { colors, formStyles } from '@/lib/theme'
import { ApiError } from '@/types/api'

export function UserFormModal({ onClose }: { onClose: () => void }) {
  const createUser = useCreateUser()
  const form = useForm<UserCreateFormValues>({
    resolver: zodResolver(userCreateSchema),
    defaultValues: { firstName: '', lastName: '', email: '', password: '' },
  })

  function submit(values: UserCreateFormValues) {
    createUser.mutate(values, { onSuccess: onClose })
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
        zIndex: 50,
      }}
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose()
      }}
    >
      <div onClick={(e) => e.stopPropagation()} style={{ background: 'white', borderRadius: 14, padding: 32, width: 400, maxWidth: '90vw' }}>
        <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 20, marginBottom: 20 }}>Novo usuário</div>
        <form onSubmit={form.handleSubmit(submit)} style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <div style={{ display: 'flex', gap: 12 }}>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 6, flex: 1 }}>
              <Label style={formStyles.label}>Nome</Label>
              <Input style={formStyles.input} {...form.register('firstName')} />
              {form.formState.errors.firstName && (
                <span style={formStyles.fieldError}>{form.formState.errors.firstName.message}</span>
              )}
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 6, flex: 1 }}>
              <Label style={formStyles.label}>Sobrenome</Label>
              <Input style={formStyles.input} {...form.register('lastName')} />
              {form.formState.errors.lastName && (
                <span style={formStyles.fieldError}>{form.formState.errors.lastName.message}</span>
              )}
            </div>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
            <Label style={formStyles.label}>E-mail</Label>
            <Input type="email" style={formStyles.input} {...form.register('email')} />
            {form.formState.errors.email && <span style={formStyles.fieldError}>{form.formState.errors.email.message}</span>}
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
            <Label style={formStyles.label}>Senha</Label>
            <Input type="password" style={formStyles.input} {...form.register('password')} />
            {form.formState.errors.password && (
              <span style={formStyles.fieldError}>{form.formState.errors.password.message}</span>
            )}
          </div>
          {createUser.isError && (
            <div style={{ fontSize: 13, color: colors.danger }}>
              {createUser.error instanceof ApiError ? createUser.error.message : 'Não foi possível criar o usuário.'}
            </div>
          )}
          <div style={{ display: 'flex', gap: 10, marginTop: 8 }}>
            <Button type="submit" disabled={createUser.isPending} style={{ ...formStyles.primaryButton, flex: 1, padding: 11 }}>
              Salvar
            </Button>
            <Button
              type="button"
              variant="outline"
              onClick={onClose}
              style={{ ...formStyles.secondaryButton, padding: '11px 20px' }}
            >
              Cancelar
            </Button>
          </div>
        </form>
      </div>
    </div>
  )
}
