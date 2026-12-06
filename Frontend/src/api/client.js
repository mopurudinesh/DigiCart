const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api'
const ADMIN_BASE_URL = import.meta.env.VITE_ADMIN_BASE_URL ?? 'http://localhost:8080/admin'
export class ApiError extends Error {
  constructor({ status, code, message, fieldErrors, path }) {
    super(message || 'The request could not be completed.')
    this.name = 'ApiError'
    this.status = status
    this.code = code
    this.fieldErrors = fieldErrors ?? {}
    this.path = path
  }
}

function readCookie(name) {
  const prefix = `${name}=`
  const cookie = document.cookie.split('; ').find((entry) => entry.startsWith(prefix))
  return cookie ? decodeURIComponent(cookie.slice(prefix.length)) : undefined
}

async function request(baseUrl, path, options = {}) {
  const method = (options.method ?? 'GET').toUpperCase()
  const headers = new Headers(options.headers)
  headers.set('Accept', 'application/json')
  const isFormData = typeof FormData !== 'undefined' && options.body instanceof FormData

  if (options.body !== undefined && !isFormData) headers.set('Content-Type', 'application/json')
  if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
    // Login/logout rotate the CSRF cookie. Fetching immediately before a write
    // keeps the header aligned with the cookie even in an already-open tab.
    const csrf = await request(API_BASE_URL, '/auth/csrf')
    const token = csrf?.token ?? (typeof document === 'undefined' ? undefined : readCookie('XSRF-TOKEN'))
    if (token) headers.set('X-XSRF-TOKEN', token)
  }

  const body = options.body !== undefined && typeof options.body !== 'string' && !isFormData
    ? JSON.stringify(options.body)
    : options.body
  const response = await fetch(`${baseUrl}${path}`, { ...options, method, headers, credentials: 'include', body })
  if (response.status === 204) return undefined

  const contentType = response.headers.get('content-type') ?? ''
  const payload = contentType.includes('application/json') ? await response.json() : undefined
  if (!response.ok) {
    throw new ApiError({
      status: response.status,
      code: payload?.code,
      message: payload?.message,
      fieldErrors: payload?.fieldErrors,
      path: payload?.path,
    })
  }
  return payload
}

export const apiClient = {
  request: (path, options) => request(API_BASE_URL, path, options),
  adminRequest: (path, options) => request(ADMIN_BASE_URL, path, options),
  ensureCsrf: async () => {
    const result = await request(API_BASE_URL, '/auth/csrf')
    return result
  },
}
