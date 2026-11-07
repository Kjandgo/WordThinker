<script setup>
import { RouterLink } from 'vue-router'
import { computed, ref, watch } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { googleLoginUrl } from '@/services/auth'

const auth = useAuthStore()
const imageFailed = ref(false)
const profileName = computed(() => auth.memberInfo?.name?.trim() || '사용자')
const profileImage = computed(() => {
  const value = auth.memberInfo?.imgUrl
  if (typeof value !== 'string' || !value.trim()) return ''
  try {
    const url = new URL(value)
    return ['https:', 'http:'].includes(url.protocol) ? url.href : ''
  } catch {
    return ''
  }
})
watch(profileImage, () => { imageFailed.value = false })
</script>

<template>
  <header class="topbar">
    <RouterLink class="brand" :to="{ name: 'vocabulary' }"><span>W</span> WordThinker</RouterLink>
    <span v-if="auth.loading" class="auth-status" role="status">로그인 확인 중…</span>
    <span v-else-if="auth.isAuthenticated" class="user-profile" :title="`${profileName}님 로그인됨`">
      <img
        v-if="profileImage && !imageFailed"
        class="profile-avatar"
        :src="profileImage"
        :alt="`${profileName}님의 프로필 사진`"
        width="40"
        height="40"
        referrerpolicy="no-referrer"
        @error="imageFailed = true"
      >
      <span v-else class="profile-avatar profile-fallback" role="img" :aria-label="`${profileName}님의 기본 프로필`">
        {{ Array.from(profileName)[0] }}
      </span>
    </span>
    <a v-else class="login-button" :href="googleLoginUrl">구글로 로그인</a>
  </header>
</template>

<style scoped>
.user-profile {
  display: inline-flex;
  flex-shrink: 0;
}

.profile-avatar {
  width: 40px;
  height: 40px;
  border: 1px solid var(--line);
  border-radius: 50%;
  object-fit: cover;
}

.profile-fallback {
  display: grid;
  place-items: center;
  background: var(--mint);
  color: var(--green);
  font-size: 16px;
  font-weight: 700;
}
</style>
