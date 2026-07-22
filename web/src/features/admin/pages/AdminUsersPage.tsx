import { useState } from 'react'
import { Button } from '@/components/ui/button'
import { useAuth } from '@/features/auth/hooks'
import { useDeleteUser, useUsers } from '@/features/users/hooks'
import { colors, formStyles } from '@/lib/theme'
import { UserFormModal } from '../components/UserFormModal'

const headerCellStyle: React.CSSProperties = {
  fontSize: 11.5,
  fontWeight: 800,
  textTransform: 'uppercase',
  letterSpacing: '0.03em',
  color: colors.muted,
}

export function AdminUsersPage() {
  const { user: currentUser } = useAuth()
  const { data, isLoading } = useUsers({ size: 100 })
  const deleteUser = useDeleteUser()
  const [modalOpen, setModalOpen] = useState(false)

  const users = data?.content ?? []

  return (
    <div>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 18 }}>
        <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 24 }}>Usuários</div>
        <Button onClick={() => setModalOpen(true)} style={{ ...formStyles.primaryButton, padding: '10px 18px', fontSize: 13.5 }}>
          + Novo usuário
        </Button>
      </div>

      {isLoading && <div style={{ color: colors.muted, fontSize: 14 }}>Carregando...</div>}

      {!isLoading && (
        <div style={{ background: colors.card, border: `1px solid ${colors.border}`, borderRadius: 12, overflow: 'hidden' }}>
          <div style={{ display: 'grid', gridTemplateColumns: '2fr 2fr 1fr 1fr', padding: '13px 20px', borderBottom: `1px solid ${colors.border}` }}>
            <div style={headerCellStyle}>Nome</div>
            <div style={headerCellStyle}>E-mail</div>
            <div style={headerCellStyle}>Papel</div>
            <div style={headerCellStyle}>Ações</div>
          </div>
          {users.map((u) => (
            <div
              key={u.id}
              style={{
                display: 'grid',
                gridTemplateColumns: '2fr 2fr 1fr 1fr',
                padding: '13px 20px',
                fontSize: 13.5,
                alignItems: 'center',
                borderBottom: `1px solid ${colors.borderLight}`,
              }}
            >
              <div>{`${u.firstName} ${u.lastName}`.trim()}</div>
              <div>{u.email}</div>
              <div>{u.id === currentUser?.id ? (currentUser.roles.includes('ADMIN') ? 'Admin' : 'Cliente') : '—'}</div>
              <div>
                <a
                  href="#"
                  onClick={(e) => {
                    e.preventDefault()
                    if (confirm(`Excluir o usuário "${u.email}"?`)) deleteUser.mutate(u.id)
                  }}
                  style={{ color: colors.danger }}
                >
                  Excluir
                </a>
              </div>
            </div>
          ))}
        </div>
      )}

      {modalOpen && <UserFormModal onClose={() => setModalOpen(false)} />}
    </div>
  )
}
