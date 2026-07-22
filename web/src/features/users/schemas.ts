import { z } from 'zod'

export const profileSchema = z.object({
  firstName: z.string().min(1, 'Primeiro nome é obrigatório'),
  lastName: z.string().min(1, 'Sobrenome é obrigatório'),
  email: z.string().min(1, 'Email é obrigatório').email('Email inválido'),
})
export type ProfileFormValues = z.infer<typeof profileSchema>

export const passwordUpdateSchema = z.object({
  currentPassword: z.string().min(1, 'Senha atual é obrigatória'),
  newPassword: z.string().min(1, 'Nova senha é obrigatória'),
})
export type PasswordUpdateFormValues = z.infer<typeof passwordUpdateSchema>

export const userCreateSchema = z.object({
  firstName: z.string().min(1, 'Primeiro nome é obrigatório'),
  lastName: z.string().min(1, 'Sobrenome é obrigatório'),
  email: z.string().min(1, 'Email é obrigatório').email('Email inválido'),
  password: z.string().min(1, 'Senha é obrigatória'),
})
export type UserCreateFormValues = z.infer<typeof userCreateSchema>
