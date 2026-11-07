import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { requestAccessToken } from '@/services/auth'

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref('')
  const memberInfo = ref(null)
  const loading = ref(false)
  const error = ref('')
  const isAuthenticated = computed(() => Boolean(accessToken.value))
  let pending = null
  let controller = null

  function refresh() {
    if (pending) return pending
    controller = new AbortController()
    const currentController = controller
    loading.value = true
    error.value = ''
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

  return { accessToken, memberInfo, loading, error, isAuthenticated, refresh, cancelRefresh }
})
