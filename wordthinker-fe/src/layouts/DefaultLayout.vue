<script setup>
import { RouterView } from 'vue-router'
import { inject, ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import AppHeader from '@/components/layout/AppHeader.vue'
import AppFooter from '@/components/layout/AppFooter.vue'
const authReady = inject('authReady', ref(true))
const auth = useAuthStore()
</script>

<template>
  <div class="app-shell">
    <AppHeader />
    <main>
      <RouterView v-slot="{ Component, route }">
        <Transition name="page-fade" mode="out-in" appear @before-leave="element => { element.inert = true }">
          <div v-if="!authReady" key="session-loading" class="session-loading" role="status" aria-live="polite">
            <span class="loading-dot" aria-hidden="true"></span>
            <p>로그인을 확인하고 있어요.</p>
          </div>
          <div v-else :key="route.name === 'oauth-callback' ? route.path : `${route.path}:${auth.isAuthenticated}`" class="page-content">
            <component :is="Component" />
          </div>
        </Transition>
      </RouterView>
    </main>
    <AppFooter />
  </div>
</template>

<style scoped>
.session-loading{min-height:45vh;display:flex;align-items:center;justify-content:center;gap:12px;color:var(--muted);font-size:14px}
.loading-dot{width:10px;height:10px;border-radius:50%;background:var(--green);animation:session-pulse 1s ease-in-out infinite alternate}
@keyframes session-pulse{to{opacity:.3}}
.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 180ms ease, transform 180ms ease;
}

.page-fade-enter-from,
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(6px);
}

@media (prefers-reduced-motion: reduce) {
  .loading-dot{animation:none}
  .page-fade-enter-from,.page-fade-leave-to{transform:none}
  .page-fade-enter-active,
  .page-fade-leave-active {
    transition: none;
  }
}
</style>
