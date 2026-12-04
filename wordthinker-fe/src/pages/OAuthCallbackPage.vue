<script setup>
import { computed, watch, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { googleLoginUrl } from '@/services/auth'
import RefreshFailedPage from '@/pages/RefreshFailedPage.vue'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const serverError = computed(() => route.query.error === 'LOGIN_FAILED')
let active = true
let attempt = 0

async function completeLogin() {
  if (serverError.value) return
  const current = ++attempt
  const success = await auth.refresh()
  if (active && current === attempt && !serverError.value && success) await router.replace({ name: 'vocabulary' })
}

watch(serverError, failed => {
  if (failed) {
    attempt++
    auth.cancelRefresh()
  } else completeLogin()
}, { immediate: true })
onBeforeUnmount(() => {
  active = false
  attempt++
  auth.cancelRefresh()
})
</script>

<template>
  <RefreshFailedPage v-if="serverError" server-error />
  <section v-else class="auth-callback" aria-labelledby="auth-title" :aria-busy="auth.loading">
    <h1 id="auth-title">구글 로그인</h1>
    <p v-if="auth.loading" role="status">로그인을 확인하고 있습니다.</p>
    <template v-else-if="auth.error">
      <p role="alert">{{ auth.error }}</p>
      <div class="auth-actions">
        <button class="login-button" @click="completeLogin">다시 확인</button>
        <a class="login-button" :href="googleLoginUrl">구글로 로그인</a>
        <RouterLink :to="{ name: 'vocabulary' }">단어장으로 돌아가기</RouterLink>
      </div>
    </template>
  </section>
</template>
