<script setup>
import { ref } from 'vue'
import { RouterLink } from 'vue-router'

const shareMessage = ref('')

async function shareSite() {
  const url = new URL(import.meta.env.BASE_URL, window.location.origin).href
  shareMessage.value = ''
  try {
    if (navigator.share) {
      await navigator.share({ title: 'WordThinker', text: '영단어를 모으고 플래시카드로 복습해 보세요.', url })
    } else if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(url)
      shareMessage.value = '링크를 복사했어요.'
    } else {
      shareMessage.value = '브라우저 주소창에서 링크를 복사해 주세요.'
    }
  } catch (error) {
    if (error.name !== 'AbortError') shareMessage.value = '공유하지 못했어요. 주소창에서 링크를 복사해 주세요.'
  }
}

const destinations = [
  { number: '01', name: 'vocabulary', title: '나만의 영단어장', description: '기억하고 싶은 단어와 뜻, 예문을 모으고 차근차근 익혀 보세요.', action: '영단어장 열기', available: true },
  { number: '02', name: 'self-test', title: '셀프 영단어테스트', description: '얼마나 기억하고 있는지, 나의 실력을 직접 확인하는 시간.', action: '준비 중인 페이지 보기', available: false },
  { number: '03', name: 'word-game', title: '영단어게임', description: '가볍게 즐기며 단어와 친해지는 새로운 학습 경험.', action: '준비 중인 페이지 보기', available: false },
]
</script>

<template>
  <section class="welcome" aria-labelledby="welcome-title">
    <div class="welcome-copy">
      <p class="eyebrow"><i aria-hidden="true" /> A LITTLE EVERY DAY</p>
      <h1 id="welcome-title">단어 하나에서,<br>더 넓은 <em>세상으로.</em></h1>
      <p class="welcome-description">오늘 만난 단어를 나만의 언어로.<br>WordThinker와 함께 작은 배움을 쌓아 보세요.</p>
      <RouterLink class="welcome-action" :to="{ name: 'vocabulary' }">영단어장으로 가기 <span aria-hidden="true">↗</span></RouterLink>
    </div>
    <div class="word-note" aria-hidden="true">
      <span class="note-label">A WORD TO BEGIN WITH</span>
      <strong>begin.</strong>
      <span class="note-pronunciation">/bɪˈɡɪn/ &nbsp; verb</span>
      <div class="note-rule" />
      <b>시작하다</b>
      <p>Every word is a new beginning.</p>
      <span class="note-footer">YOUR NEXT CHAPTER &nbsp; →</span>
    </div>
  </section>

  <section class="learning-paths" aria-labelledby="paths-title">
    <div class="paths-heading"><h2 id="paths-title">나의 배움, 나의 방식</h2><p>단어를 모으고, 확인하고, 즐겨 보세요.</p></div>
    <div class="path-grid">
      <RouterLink v-for="item in destinations" :key="item.name" class="path-card" :to="{ name: item.name }">
        <div class="path-meta"><span>{{ item.number }}</span><small v-if="!item.available">개발 중</small><small v-else class="available">지금 시작</small></div>
        <h3>{{ item.title }}</h3>
        <p>{{ item.description }}</p>
        <span class="path-action">{{ item.action }} <span aria-hidden="true">→</span></span>
      </RouterLink>
    </div>
  </section>
  <section class="study-guide" aria-labelledby="guide-title">
    <p class="eyebrow">A SIMPLE ROUTINE</p>
    <h2 id="guide-title">나만의 영단어장으로 꾸준히 복습해요</h2>
    <div class="guide-grid">
      <div><h3>01. 단어와 예문 기록하기</h3><p>기억하고 싶은 영단어와 뜻을 직접 적고, 예문을 함께 남겨 쓰임을 익혀 보세요.</p></div>
      <div><h3>02. 가리고 떠올리기</h3><p>단어 또는 뜻을 가린 뒤 스스로 답을 떠올려 보세요. 검색과 필터로 복습할 단어를 고를 수 있어요.</p></div>
      <div><h3>03. 플래시카드로 복습하기</h3><p>저장한 단어를 카드로 넘기며 다시 확인하세요. 학습 상태를 표시해 반복할 단어를 살펴볼 수 있어요.</p></div>
    </div>
    <p class="guide-note">로그인 없이 시작할 수 있어요. 비회원 단어는 현재 브라우저에 저장되며, 로그인한 회원은 서버 단어장을 사용합니다.</p>
    <div class="share-row">
      <RouterLink class="guide-action" :to="{ name: 'vocabulary' }">내 영단어장 시작하기 →</RouterLink>
      <button type="button" class="share-action" @click="shareSite">WordThinker 공유하기</button>
    </div>
    <p class="share-message" role="status">{{ shareMessage }}</p>
  </section>
</template>

<style scoped>
.welcome { display: grid; grid-template-columns: 1.4fr 1fr; gap: 64px; align-items: center; padding: 88px 0 76px; }
.welcome > *, .path-grid > * { min-width: 0; overflow-wrap: anywhere; }
.welcome h1 { margin: 24px 0; font-size: clamp(36px, 4.5vw, 58px); line-height: 1.35; letter-spacing: -2.5px; font-weight: 600; }
.welcome h1 em { color: var(--green); font-style: normal; }
.welcome-description { color: var(--muted); font-size: 15px; line-height: 1.9; }
.welcome-action { display: inline-flex; align-items: center; gap: 32px; margin-top: 22px; padding: 17px 24px; background: var(--green); color: white; border-radius: 6px; text-decoration: none; font-size: 14px; font-weight: 600; }
.welcome-action:hover { background: var(--ink); }
.word-note { padding: 38px; border: 1px solid var(--line); border-radius: 6px 6px 48px 6px; background: var(--paper); box-shadow: 12px 14px 0 var(--mint); transform: rotate(2deg); }
.note-label, .note-footer { color: var(--green); font-size: 10px; letter-spacing: 1.8px; }
.word-note strong { display: block; margin: 22px 0 4px; color: var(--green); font: 72px 'DM Serif Display', serif; }
.note-pronunciation { color: var(--muted); font-size: 12px; }
.note-rule { height: 1px; margin: 28px 0 22px; background: var(--line); }
.word-note b { font-size: 17px; }
.word-note p { margin: 10px 0 36px; color: var(--muted); font: italic 16px 'DM Serif Display', serif; }
.paths-heading { display: flex; align-items: baseline; justify-content: space-between; gap: 16px; padding-bottom: 22px; border-bottom: 1px solid var(--ink); }
.paths-heading h2 { margin: 0; font-size: 22px; font-weight: 500; letter-spacing: -.8px; }
.paths-heading p { margin: 0; color: var(--muted); font-size: 12px; }
.path-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 18px; margin-top: 24px; }
.path-card { display: flex; flex-direction: column; padding: 26px; border: 1px solid var(--line); border-radius: 6px; background: var(--paper); color: var(--ink); text-decoration: none; }
.path-card:hover { border-color: var(--green); background: #f0f4ee; }
.path-meta { display: flex; justify-content: space-between; align-items: center; color: var(--orange); font: italic 18px 'DM Serif Display', serif; }
.path-meta small { padding: 4px 9px; border-radius: 20px; color: var(--muted); background: var(--cream); font: 10px 'Noto Sans KR', sans-serif; }
.path-meta .available { background: var(--mint); color: var(--green); }
.path-card h3 { margin: 24px 0 10px; font-size: 18px; font-weight: 600; }
.path-card p { margin: 0 0 28px; color: var(--muted); font-size: 13px; line-height: 1.8; }
.path-action { display: flex; justify-content: space-between; gap: 10px; margin-top: auto; color: var(--green); font-size: 12px; }
.study-guide { margin: 80px 0 32px; padding: 36px; border-radius: 6px; background: var(--mint); }
.study-guide h2 { margin: 12px 0 26px; font-size: clamp(22px, 3vw, 30px); }
.guide-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 28px; }
.guide-grid h3 { font-size: 15px; }
.guide-grid p, .guide-note { color: var(--muted); font-size: 13px; line-height: 1.8; }
.guide-note { margin-top: 24px; }
.share-row { display: flex; flex-wrap: wrap; align-items: center; gap: 12px; margin-top: 24px; }
.guide-action, .share-action { display: inline-flex; align-items: center; min-height: 44px; padding: 10px 16px; border: 1px solid var(--green); border-radius: 6px; color: var(--green); background: transparent; font: inherit; font-size: 13px; text-decoration: none; cursor: pointer; }
.guide-action { background: var(--green); color: white; }
.share-message { min-height: 1.5em; margin: 8px 0 0; color: var(--green); font-size: 13px; }
a:focus-visible, button:focus-visible { outline: 3px solid var(--orange); outline-offset: 4px; }
@media (max-width: 800px) {
  .welcome { gap: 32px; padding: 56px 0; }
  .word-note { padding: 26px; }
  .word-note strong { font-size: 56px; }
  .path-grid, .guide-grid { grid-template-columns: 1fr; }
}
@media (max-width: 520px) {
  .welcome { grid-template-columns: 1fr; gap: 40px; padding: 40px 0 48px; }
  .study-guide { margin-top: 56px; padding: 24px; }
  .word-note { margin: 0 14px 0 4px; transform: none; }
  .paths-heading { align-items: flex-start; flex-direction: column; gap: 10px; }
  .welcome-action { justify-content: space-between; width: 100%; }
}
</style>
