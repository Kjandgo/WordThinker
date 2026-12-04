<script setup>
import { computed, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { useVocabulary } from '@/composables/useVocabulary'
const vocabulary = useVocabulary({ allPages: true })
const questions = ref([])
const index = ref(0)
const revealed = ref(false)
const results = ref([])
const started = ref(false)
const eligible = computed(() => vocabulary.words.value.filter(item => item.word && item.meaning))
const current = computed(() => questions.value[index.value])
const finished = computed(() => started.value && index.value >= questions.value.length)
const correctCount = computed(() => results.value.filter(result => result.correct).length)
function startTest() {
  questions.value = [...eligible.value].sort(() => Math.random() - 0.5).map(item => ({ word: item.word, meaning: item.meaning }))
  index.value = 0
  results.value = []
  revealed.value = false
  started.value = questions.value.length > 0
}
function answer(correct) {
  if (!revealed.value || !current.value) return
  results.value.push({ ...current.value, correct })
  index.value++
  revealed.value = false
}
watch(vocabulary.session, () => { started.value = false; questions.value = []; results.value = [] }, { flush: 'sync' })
</script>
<template>
  <section class="test-page">
    <h1>영단어테스트</h1>
    <p class="intro">저장한 영단어의 뜻을 떠올리고, 정답을 확인해 보세요.</p>
    <div v-if="vocabulary.loading.value" class="panel" role="status">단어를 불러오는 중…</div>
    <div v-else-if="vocabulary.error.value" class="panel" role="alert"><p>{{ vocabulary.error.value }}</p><button type="button" @click="vocabulary.reload">다시 불러오기</button></div>
    <div v-else-if="!started" class="panel">
      <h2>나의 단어로 테스트하기</h2><p>단어와 뜻이 있는 {{ eligible.length }}개의 단어가 무작위 순서로 나옵니다.</p>
      <button v-if="eligible.length" type="button" @click="startTest">테스트 시작</button>
      <RouterLink v-else class="button" :to="{ name: 'vocabulary' }">영단어장에 단어 추가하기</RouterLink>
    </div>
    <div v-else-if="finished" class="panel" aria-live="polite">
      <h2>테스트 완료!</h2><p>{{ questions.length }}개 중 {{ correctCount }}개를 맞혔어요.</p>
      <ul class="results"><li v-for="(result, resultIndex) in results" :key="resultIndex"><strong>{{ result.word }}</strong> · {{ result.meaning }} <span>{{ result.correct ? '맞힘' : '다시 복습' }}</span></li></ul>
      <button type="button" @click="startTest">다시 테스트하기</button>
    </div>
    <div v-else class="panel" aria-live="polite">
      <p class="progress">{{ index + 1 }} / {{ questions.length }}</p><h2 class="word">{{ current.word }}</h2>
      <p v-if="revealed" class="meaning">{{ current.meaning }}</p><p v-else>뜻을 떠올린 후 정답을 확인해 주세요.</p>
      <button v-if="!revealed" type="button" @click="revealed = true">정답 확인</button>
      <div v-else class="actions"><button type="button" class="secondary" @click="answer(false)">다시 복습할게요</button><button type="button" @click="answer(true)">맞혔어요</button></div>
    </div>
  </section>
</template>
<style scoped>
.test-page{max-width:720px;margin:0 auto;padding:28px 0 64px}h1{margin:0;font-size:24px}.intro,.panel p{color:var(--muted);line-height:1.8}.intro{margin-bottom:28px}.panel{padding:32px;border:1px solid var(--line);border-radius:8px;background:var(--paper);overflow-wrap:anywhere}.panel h2{margin:0 0 16px;font-size:20px}.panel .word{margin:32px 0;font-size:clamp(28px,6vw,44px);color:var(--green)}.panel .meaning{color:var(--ink);font-size:18px;font-weight:600}.progress{font-size:13px}button,.button{display:inline-flex;align-items:center;justify-content:center;min-height:44px;padding:10px 18px;border:1px solid var(--green);border-radius:6px;background:var(--green);color:white;font:inherit;font-size:13px;cursor:pointer;text-decoration:none}button.secondary{background:var(--paper);color:var(--green)}button:focus-visible,.button:focus-visible{outline:3px solid var(--orange);outline-offset:3px}.actions{display:flex;flex-wrap:wrap;gap:10px}.results{padding:0;list-style:none}.results li{padding:12px 0;border-bottom:1px solid var(--line);line-height:1.6}.results span{float:right;color:var(--green);font-size:12px}@media(max-width:520px){.panel{padding:24px}.actions button{flex:1}}
</style>
