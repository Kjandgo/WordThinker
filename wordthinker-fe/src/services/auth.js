export const backendUrl = (import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080').replace(/\/$/, '')
export const googleLoginUrl = `${backendUrl}/oauth2/authorization/google`

export async function requestLogout(accessToken, signal) {
  const response = await fetch(`${backendUrl}/api/auth/logout`, {
    method: 'POST',
    credentials: 'include',
    cache: 'no-store',
    headers: accessToken ? { Authorization: `Bearer ${accessToken}` } : {},
    signal,
  })
  if (!response.ok) {
    throw new Error('로그아웃하지 못했습니다. 잠시 후 다시 시도해 주세요.')
  }
}

export async function requestAccessToken(signal) {
  const response = await fetch(`${backendUrl}/api/auth/refresh`, {
    method: 'POST',
    credentials: 'include',
    cache: 'no-store',
    signal,
  })
  if (!response.ok) {
    const body = typeof response.json === 'function' ? await response.json().catch(() => null) : null
    const error = new Error(response.status === 401 || response.status === 403
      ? '로그인이 필요합니다. 구글로 다시 로그인해 주세요.'
      : '로그인을 확인하지 못했습니다. 잠시 후 다시 시도해 주세요.')
    if ((response.status === 401 || response.status === 403) && ['INVALID_REFRESH_TOKEN', 'REFRESH_TOKEN_NOT_EXISTS'].includes(body?.errorCode)) {
      error.code = body.errorCode
    }
    throw error
  }
  const data = await response.json()
  if (typeof data.accessToken !== 'string' || !data.accessToken.trim()) {
    throw new Error('로그인 응답을 확인하지 못했습니다. 다시 로그인해 주세요.')
  }
  return data
}
