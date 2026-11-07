<script setup>
import { onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { googleLoginUrl } from '@/services/auth'

const router = useRouter()
const auth = useAuthStore()
let active = true

async function completeLogin() {
  const success = await auth.refresh()
  if (active && success) await router.replace({ name: 'vocabulary' })
}

onMounted(completeLogin)
onBeforeUnmount(() => {
  active = false
  auth.cancelRefresh()
})
</script>

<template>
  <section class="auth-callback" aria-labelledby="auth-title" :aria-busy="auth.loading">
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
