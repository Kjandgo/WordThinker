<script setup>
import { RouterLink } from 'vue-router'
import { googleLoginUrl } from '@/services/auth'

defineProps({ serverError: Boolean })
</script>

<template>
  <section class="refresh-failed" aria-labelledby="refresh-failed-title">
    <span class="eyebrow">로그인 확인</span>
    <h1 id="refresh-failed-title">{{ serverError ? '서버 오류로 로그인하지 못했어요' : '로그인 정보가 만료되었거나 유효하지 않아요' }}</h1>
    <p>{{ serverError ? '잠시 후 구글 계정으로 다시 로그인해 주세요.' : '계속 이용하려면 구글 계정으로 다시 로그인해 주세요.' }}</p>
    <div class="actions">
      <a class="login" :href="googleLoginUrl">구글로 다시 로그인</a>
      <RouterLink class="guest" :to="{ name: 'vocabulary' }">비회원으로 단어장 이용하기</RouterLink>
    </div>
  </section>
</template>

<style scoped>
.refresh-failed{max-width:620px;margin:64px auto;padding:40px 28px;border:1px solid var(--line);border-radius:12px;background:var(--paper);text-align:center}
.eyebrow{color:var(--green);font-size:12px;font-weight:700}
h1{margin:14px 0;font-size:clamp(22px,4vw,30px);line-height:1.4}
p{color:var(--muted);font-size:14px;line-height:1.8}
.actions{display:flex;flex-wrap:wrap;justify-content:center;gap:12px;margin-top:28px}
.actions a{display:inline-flex;align-items:center;justify-content:center;min-height:44px;padding:10px 18px;border:1px solid var(--green);border-radius:6px;font-size:13px;font-weight:600;text-decoration:none}
.login{background:var(--green);color:white}.guest{background:var(--paper);color:var(--green)}
.actions a:focus-visible{outline:2px solid var(--orange);outline-offset:3px}
@media(max-width:520px){.refresh-failed{margin:32px auto;padding:28px 18px}.actions{flex-direction:column}}
</style>
