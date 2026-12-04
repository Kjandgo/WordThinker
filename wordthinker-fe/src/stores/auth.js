import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { requestAccessToken, requestLogout } from '@/services/auth'

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref('')
  const memberInfo = ref(null)
  const loading = ref(false)
  const error = ref('')
  const loggingOut = ref(false)
  const logoutError = ref('')
  const refreshFailure = ref(null)
  const isAuthenticated = computed(() => Boolean(accessToken.value))
  let pending = null
  let controller = null

  function refresh() {
    if (loggingOut.value) return Promise.resolve(false)
    if (pending) return pending
    controller = new AbortController()
    const currentController = controller
    const wasAuthenticated = isAuthenticated.value
    loading.value = true
    error.value = ''
    refreshFailure.value = null
    const timeout = setTimeout(() => currentController.abort(), 15000)
    pending = (async () => {
      try {
        const data = await requestAccessToken(currentController.signal)
        accessToken.value = data.accessToken
        memberInfo.value = data.memberInfo ?? null
        return true
      } catch (cause) {
        accessToken.value = ''
        memberInfo.value = null
        error.value = cause.name === 'AbortError'
          ? '로그인 확인이 중단되었거나 시간이 초과되었습니다. 다시 시도해 주세요.'
          : cause instanceof TypeError
            ? '서버에 연결할 수 없습니다. 연결 상태를 확인하고 다시 시도해 주세요.'
            : cause.message
        if (cause.code) refreshFailure.value = { code: cause.code, wasAuthenticated }
        return false
      } finally {
        clearTimeout(timeout)
        loading.value = false
        pending = null
        controller = null
      }
    })()
    return pending
  }

  function cancelRefresh() {
    controller?.abort()
  }

  async function logout() {
    if (loggingOut.value) return false
    loggingOut.value = true
    logoutError.value = ''
    // Finish an existing refresh before clearing the server cookie and session.
    if (pending) await pending
    const logoutController = new AbortController()
    const timeout = setTimeout(() => logoutController.abort(), 15000)
    try {
      await requestLogout(accessToken.value, logoutController.signal)
      accessToken.value = ''
      memberInfo.value = null
      error.value = ''
      return true
    } catch (cause) {
      logoutError.value = cause.name === 'AbortError'
        ? '로그아웃 요청 시간이 초과되었습니다. 다시 시도해 주세요.'
        : cause instanceof TypeError
          ? '서버에 연결할 수 없습니다. 연결 상태를 확인하고 다시 시도해 주세요.'
          : cause.message
      return false
    } finally {
      clearTimeout(timeout)
      loggingOut.value = false
    }
  }

  return { accessToken, memberInfo, loading, error, isAuthenticated, refresh, cancelRefresh, loggingOut, logoutError, logout, refreshFailure }
})
