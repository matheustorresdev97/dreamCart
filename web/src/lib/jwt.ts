export interface JwtPayload {
  sub: string
  roles: string[]
  userId: number
  iat: number
  exp: number
}

export function decodeJwt(token: string): JwtPayload {
  const payload = token.split('.')[1]
  const base64 = payload.replace(/-/g, '+').replace(/_/g, '/')
  const json = decodeURIComponent(
    atob(base64)
      .split('')
      .map((c) => '%' + c.charCodeAt(0).toString(16).padStart(2, '0'))
      .join(''),
  )
  return JSON.parse(json) as JwtPayload
}

export function isJwtExpired(payload: JwtPayload): boolean {
  return payload.exp * 1000 <= Date.now()
}
