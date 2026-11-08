import { backendUrl } from '@/services/auth'
import { useAuthStore } from '@/stores/auth'

// Backend API calls only. Keep n8n and third-party requests on their own clients.
export async function apiFetch(path, options = {}) {
  if (typeof path !== 'string' || !path.startsWith('/api/')) {
    throw new TypeError('백엔드 API 경로는 /api/로 시작해야 합니다.')
  }
  const auth = useAuthStore()
  const request = new Request(`${backendUrl}${path}`, { credentials: 'include', ...options })
  const token = auth.accessToken
  function send(accessToken) {
    const attempt = request.clone()
    if (accessToken) attempt.headers.set('Authorization', `Bearer ${accessToken}`)
    else attempt.headers.delete('Authorization')
    return fetch(attempt)
  }

  const response = await send(token)
  if (response.status !== 401 || new URL(request.url).pathname === '/api/auth/refresh') return response
  const data = await response.clone().json().catch(() => null)
  if (data?.errorCode !== 'ACCESS_TOKEN_EXPIRED') return response

  request.signal.throwIfAborted()
  // A slower 401 may arrive after another request has already refreshed the token.
  if (!auth.accessToken || auth.accessToken === token) {
    const refreshed = await auth.refresh()
    request.signal.throwIfAborted()
    if (!refreshed) return response
  }
  request.signal.throwIfAborted()
  // Return the retry response directly so another 401 cannot start a retry loop.
  return send(auth.accessToken)
}
