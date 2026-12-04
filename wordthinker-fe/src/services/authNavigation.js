import { watch } from 'vue'

export function watchRefreshFailures(auth, router) {
  return watch(() => auth.refreshFailure, failure => {
    if (!failure || auth.loggingOut || router.currentRoute.value.name === 'refresh-failed') return
    const loginAttempt = router.currentRoute.value.name === 'oauth-callback'
    if (failure.code === 'INVALID_REFRESH_TOKEN' || (failure.code === 'REFRESH_TOKEN_NOT_EXISTS' && (failure.wasAuthenticated || loginAttempt))) {
      router.replace({ name: 'refresh-failed' })
    }
  }, { flush: 'sync' })
}
