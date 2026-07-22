export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  firstName: string
  lastName: string
  email: string
  password: string
}

export interface AuthResponse {
  token: string
  tokenType: string
  expiresIn: number
}

export interface RegisteredUser {
  id: number
  firstName: string
  lastName: string
  email: string
}

export interface AuthUser {
  id: number
  email: string
  roles: string[]
}
