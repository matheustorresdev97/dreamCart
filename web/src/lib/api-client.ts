import { ApiError, type ApiErrorBody, type Pageable } from '@/types/api'
import { getToken } from '@/lib/token-storage'

const baseUrl = import.meta.env.VITE_API_URL

export const apiBaseUrl = baseUrl

interface RequestOptions extends Omit<RequestInit, 'body'> {
  body?: unknown
  isFormData?: boolean
  auth?: boolean
}

async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { body, isFormData, auth = true, headers, ...rest } = options
  const finalHeaders = new Headers(headers)

  if (!isFormData && body !== undefined) {
    finalHeaders.set('Content-Type', 'application/json')
  }

  if (auth) {
    const token = getToken()
    if (token) finalHeaders.set('Authorization', `Bearer ${token}`)
  }

  const response = await fetch(`${baseUrl}${path}`, {
    ...rest,
    headers: finalHeaders,
    body: isFormData ? (body as FormData) : body !== undefined ? JSON.stringify(body) : undefined,
  })

  if (response.status === 204) {
    return undefined as T
  }

  const contentType = response.headers.get('content-type') ?? ''

  if (!response.ok) {
    if (contentType.includes('application/json')) {
      const errorBody = (await response.json()) as ApiErrorBody
      throw new ApiError(errorBody)
    }
    throw new ApiError({
      timestamp: new Date().toISOString(),
      status: response.status,
      error: response.statusText,
      message: response.statusText || 'Erro inesperado',
    })
  }

  if (contentType.includes('application/json')) {
    return (await response.json()) as T
  }

  return (await response.blob()) as T
}

export function buildQuery(params: Record<string, unknown> = {}): string {
  const search = new URLSearchParams()
  for (const [key, value] of Object.entries(params)) {
    if (value === undefined || value === null || value === '') continue
    if (Array.isArray(value)) {
      value.forEach((item) => search.append(key, String(item)))
    } else {
      search.set(key, String(value))
    }
  }
  const qs = search.toString()
  return qs ? `?${qs}` : ''
}

export function pageableQuery(pageable: Pageable = {}, extra: Record<string, unknown> = {}): string {
  return buildQuery({ ...pageable, ...extra })
}

export const apiClient = {
  get: <T>(path: string, options?: RequestOptions) => request<T>(path, { ...options, method: 'GET' }),
  post: <T>(path: string, body?: unknown, options?: RequestOptions) =>
    request<T>(path, { ...options, method: 'POST', body }),
  put: <T>(path: string, body?: unknown, options?: RequestOptions) =>
    request<T>(path, { ...options, method: 'PUT', body }),
  patch: <T>(path: string, body?: unknown, options?: RequestOptions) =>
    request<T>(path, { ...options, method: 'PATCH', body }),
  delete: <T>(path: string, options?: RequestOptions) => request<T>(path, { ...options, method: 'DELETE' }),
}
