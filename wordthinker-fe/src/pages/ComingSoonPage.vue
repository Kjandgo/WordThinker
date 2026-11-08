<script setup>
import { RouterLink } from 'vue-router'

defineProps({
  title: { type: String, required: true },
  description: { type: String, required: true },
})
</script>

<template>
  <section class="coming-soon" aria-labelledby="coming-soon-title">
    <span class="status-badge">개발 중</span>
    <p class="coming-label">SOMETHING NEW IS GROWING</p>
    <h1 id="coming-soon-title">{{ title }}</h1>
    <p class="description">{{ description }}<br>조금만 기다려 주세요. 그동안 나만의 단어장을 채워 볼까요?</p>
    <div class="coming-actions">
      <RouterLink class="vocabulary-link" :to="{ name: 'vocabulary' }">영단어장으로 가기 <span aria-hidden="true">→</span></RouterLink>
      <RouterLink :to="{ name: 'home' }">홈으로 돌아가기</RouterLink>
    </div>
  </section>
</template>

<style scoped>
.coming-soon { min-height: 60vh; display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 80px 0 40px; text-align: center; }
.status-badge { padding: 7px 16px; border: 1px solid var(--line); border-radius: 20px; background: var(--mint); color: var(--green); font-size: 12px; }
.coming-label { margin: 28px 0 12px; color: var(--green); font-size: 10px; letter-spacing: 2px; }
h1 { margin: 0 0 22px; font-size: clamp(28px, 5vw, 44px); letter-spacing: -1.5px; font-weight: 600; }
.description { margin: 0; color: var(--muted); font-size: 14px; line-height: 2; }
.coming-actions { display: flex; align-items: center; justify-content: center; flex-wrap: wrap; gap: 24px; margin-top: 34px; }
.coming-actions a { min-height: 44px; display: inline-flex; align-items: center; color: var(--green); font-size: 13px; text-underline-offset: 5px; }
.coming-actions .vocabulary-link { padding: 14px 22px; gap: 24px; border-radius: 6px; background: var(--green); color: white; text-decoration: none; }
a:focus-visible { outline: 3px solid var(--orange); outline-offset: 4px; }
@media (max-width: 520px) { .coming-soon { padding-top: 56px; } .coming-actions { flex-direction: column; gap: 12px; } }
</style>
