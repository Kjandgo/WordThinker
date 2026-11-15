<script setup>
import { RouterLink } from 'vue-router'
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { googleLoginUrl } from '@/services/auth'

const auth = useAuthStore()
const imageFailed = ref(false)
const profileRoot = ref(null)
const profileButton = ref(null)
const profileOpen = ref(false)
const loginHintDismissed = ref(false)

function closeOnOutside(event) {
  if (!profileRoot.value?.contains(event.target)) profileOpen.value = false
}

async function closeOnEscape(event) {
  if (event.key !== 'Escape' || !profileOpen.value) return
  profileOpen.value = false
  await nextTick()
  profileButton.value?.focus()
}

onMounted(() => {
  document.addEventListener('pointerdown', closeOnOutside)
})
onUnmounted(() => {
  document.removeEventListener('pointerdown', closeOnOutside)
})
watch(() => auth.isAuthenticated, () => { profileOpen.value = false })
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
    <RouterLink class="brand" :to="{ name: 'home' }"><span>W</span> WordThinker</RouterLink>
    <nav class="main-nav" aria-label="주 메뉴">
      <RouterLink :to="{ name: 'vocabulary' }">영단어</RouterLink>
      <RouterLink :to="{ name: 'self-test' }">셀프 영단어테스트</RouterLink>
      <RouterLink :to="{ name: 'word-game' }">영단어게임</RouterLink>
    </nav>
    <div class="auth-slot">
    <Transition name="auth-fade" mode="out-in" appear>
    <span v-if="auth.loading && !auth.isAuthenticated" class="auth-status" role="status">로그인 확인 중…</span>
    <div
      v-else-if="auth.isAuthenticated"
      ref="profileRoot"
      class="user-profile"
      @keydown.esc.stop="closeOnEscape"
      @focusout="closeOnOutside({ target: $event.relatedTarget })"
    >
      <button
        ref="profileButton"
        class="profile-button"
        type="button"
        :aria-label="`${profileName}님 계정 메뉴`"
        :aria-expanded="profileOpen"
        aria-controls="profile-dropdown"
        @click="profileOpen = !profileOpen"
      >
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
      </button>
      <div v-if="profileOpen" id="profile-dropdown" class="profile-dropdown">
        <p class="profile-name">{{ profileName }}님</p>
        <button type="button" class="logout-button" :disabled="auth.loggingOut" :aria-busy="auth.loggingOut" @click="auth.logout()">
          {{ auth.loggingOut ? '로그아웃 중…' : '로그아웃' }}
        </button>
        <p v-if="auth.logoutError" class="logout-notice" role="alert">{{ auth.logoutError }}</p>
      </div>
    </div>
    <a
      v-else
      class="google-login"
      :class="{ 'hint-dismissed': loginHintDismissed }"
      :href="googleLoginUrl"
      aria-label="구글로 로그인"
      aria-describedby="google-login-hint"
      @mouseenter="loginHintDismissed = false"
      @focus="loginHintDismissed = false"
      @keydown.esc="loginHintDismissed = true"
    >
      <span id="google-login-hint" class="login-hint" role="tooltip">구글로 간편하게 로그인 하세요</span>
      <svg viewBox="0 0 24 24" width="22" height="22" aria-hidden="true">
        <path fill="#4285f4" d="M21.6 12.23c0-.71-.06-1.39-.18-2.05H12v3.88h5.38a4.6 4.6 0 0 1-2 3.02v2.51h3.24c1.9-1.75 2.98-4.33 2.98-7.36Z" />
        <path fill="#34a853" d="M12 22c2.7 0 4.96-.9 6.62-2.41l-3.24-2.51c-.9.6-2.04.97-3.38.97-2.6 0-4.81-1.76-5.6-4.12H3.06v2.59A10 10 0 0 0 12 22Z" />
        <path fill="#fbbc05" d="M6.4 13.93a6 6 0 0 1 0-3.86V7.48H3.06a10 10 0 0 0 0 9.04l3.34-2.59Z" />
        <path fill="#ea4335" d="M12 5.95c1.47 0 2.79.51 3.82 1.51l2.86-2.87A9.6 9.6 0 0 0 12 2a10 10 0 0 0-8.94 5.48l3.34 2.59C7.19 7.71 9.4 5.95 12 5.95Z" />
      </svg>
    </a>
    </Transition>
    </div>
  </header>
</template>

<style scoped>
.auth-slot{display:flex;align-items:center;justify-content:flex-end;min-width:44px;min-height:44px;flex-shrink:0}
.auth-status{font-size:12px;color:var(--muted)}
.auth-fade-enter-active,
.auth-fade-leave-active {
  transition: opacity 180ms ease, transform 180ms ease;
}

.auth-fade-enter-from,
.auth-fade-leave-to {
  opacity: 0;
  transform: translateY(4px);
}

@media (prefers-reduced-motion: reduce) {
  .auth-fade-enter-from,.auth-fade-leave-to{transform:none}
  .auth-fade-enter-active,
  .auth-fade-leave-active {
    transition: none;
  }
}

.topbar {
  gap: 24px;
}

.main-nav {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-right: auto;
}

.main-nav a {
  display: inline-flex;
  align-items: center;
  min-height: 44px;
  padding: 8px 12px;
  border-radius: 6px;
  color: var(--muted);
  font-size: 13px;
  text-decoration: none;
  white-space: nowrap;
}

.main-nav a:hover,
.main-nav .router-link-active {
  color: var(--green);
  background: var(--mint);
}

.main-nav a:focus-visible {
  outline: 2px solid var(--orange);
  outline-offset: 2px;
}

@media (max-width: 800px) {
  .topbar {
    height: auto;
    min-height: 82px;
    flex-wrap: wrap;
    gap: 10px;
    padding-top: 14px;
    padding-bottom: 10px;
  }

  .brand {
    margin-right: auto;
  }

  .main-nav {
    order: 1;
    width: 100%;
    margin: 0;
    gap: 2px;
    flex-wrap: wrap;
  }

  .main-nav a {
    padding: 8px;
    font-size: 12px;
  }
}

.user-profile {
  position: relative;
  display: inline-flex;
  flex-shrink: 0;
}

.google-login,
.profile-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  padding: 0;
  border: 1px solid var(--line);
  border-radius: 50%;
  background: var(--paper);
  cursor: pointer;
  text-decoration: none;
}

.google-login:hover,
.profile-button:hover {
  background: var(--mint);
  border-color: var(--green);
}

.google-login {
  position: relative;
}

.login-hint {
  position: absolute;
  right: calc(100% + 12px);
  top: 50%;
  z-index: 6;
  width: max-content;
  max-width: calc(100vw - 100px);
  padding: 10px 14px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--paper);
  box-shadow: 0 4px 16px #2030261a;
  color: var(--green);
  font-size: 13px;
  line-height: 1.5;
  text-align: left;
  transform: translateY(-50%);
  visibility: hidden;
}

.login-hint::after {
  content: '';
  position: absolute;
  left: 100%;
  top: 0;
  width: 13px;
  height: 100%;
}

.google-login:not(.hint-dismissed):hover .login-hint,
.google-login:not(.hint-dismissed):focus-visible .login-hint {
  visibility: visible;
}

.google-login:focus-visible,
.profile-button:focus-visible {
  outline: 3px solid var(--orange);
  outline-offset: 3px;
}

.profile-dropdown {
  position: absolute;
  top: calc(100% + 10px);
  right: 0;
  z-index: 5;
  width: 190px;
  padding: 12px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: var(--paper);
  box-shadow: 0 8px 24px #2030261a;
}

.profile-name {
  margin: 0 0 10px;
  padding: 0 6px 10px;
  border-bottom: 1px solid var(--line);
  font-size: 13px;
  overflow-wrap: anywhere;
}

.logout-button {
  width: 100%;
  padding: 10px 6px;
  border: 0;
  border-radius: 6px;
  text-align: left;
  background: transparent;
  color: var(--muted);
  font-size: 13px;
  cursor: pointer;
}

.logout-button:hover:not(:disabled) {
  background: var(--mint);
  color: var(--green);
}

.logout-button:disabled {
  cursor: wait;
}

.logout-notice {
  margin: 4px 6px 0;
  color: var(--muted);
  font-size: 11px;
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

@media (max-width: 600px) {
  .main-nav { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .main-nav a { justify-content: center; padding: 8px 2px; font-size: 11px; white-space: normal; text-align: center; }
  .brand { font-size: 20px; gap: 6px; }
  .profile-dropdown { width: min(240px, calc(100vw - 48px)); }
  .logout-button { min-height: 44px; }
}
</style>
