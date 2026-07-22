export interface Page<T> {
  content: T[]
  page: {
    size: number
    number: number
    totalElements: number
    totalPages: number
  }
}

export interface Pageable {
  page?: number
  size?: number
  sort?: string | string[]
}

export interface ApiErrorBody {
  timestamp: string
  status: number
  error: string
  message: string
  errors?: Record<string, string>
}

export class ApiError extends Error {
  status: number
  errors?: Record<string, string>

  constructor(body: ApiErrorBody) {
    super(body.message)
    this.name = 'ApiError'
    this.status = body.status
    this.errors = body.errors
  }
}
