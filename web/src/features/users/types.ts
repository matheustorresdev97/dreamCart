export interface User {
  id: number
  firstName: string
  lastName: string
  email: string
}

export interface UserRequest {
  firstName: string
  lastName: string
  email: string
  password: string
}

export interface UserUpdateRequest {
  firstName: string
  lastName: string
  email: string
}

export interface PasswordUpdateRequest {
  currentPassword: string
  newPassword: string
}
