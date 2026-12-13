<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { googleLoginUrl } from '@/services/auth'
import { requestTestWords } from '@/services/wordTest'

const auth = useAuthStore()
const count = ref(10)
const questions = ref([])
const answers = ref([])
const entries = ref([])
const elapsed = ref(0)
const phase = ref('setup')
const error = ref('')
const correctCount = computed(() => answers.value.filter(item => item.correct).length)
const score = computed(() => Math.round(correctCount.value * 100 / questions.value.length))
const formattedTime = computed(() => {
  const seconds = Math.floor(elapsed.value / 1000)
  return `${String(Math.floor(seconds / 60)).padStart(2, '0')}:${String(seconds % 60).padStart(2, '0')}`
})
let controller
let generation = 0
let frame
let startedAt = 0

function tick(now) {
  elapsed.value = now - startedAt
  frame = requestAnimationFrame(tick)
}

function reset() {
  generation++
  controller?.abort()
  cancelAnimationFrame(frame)
  phase.value = 'setup'
  questions.value = []
  answers.value = []
  entries.value = []
  elapsed.value = 0
  error.value = ''
}
watch(() => auth.isAuthenticated, reset, { flush: 'sync' })
onBeforeUnmount(reset)

async function start() {
  if (!auth.isAuthenticated || phase.value === 'loading') return
  if (!Number.isInteger(count.value) || count.value < 10 || count.value > 100) {
    error.value = '단어 개수는 10부터 100까지 입력해주세요.'
    return
  }
  const currentGeneration = ++generation
  const operation = new AbortController()
  controller = operation
  const timeout = setTimeout(() => operation.abort(), 15000)
  error.value = ''
  phase.value = 'loading'
  try {
    const words = await requestTestWords(count.value, operation.signal)
    if (currentGeneration !== generation || !auth.isAuthenticated) return
    if (!words.length) {
      error.value = '테스트할 단어가 없습니다. 단어장에 단어를 추가해주세요.'
      phase.value = 'setup'
      return
    }
    questions.value = words
    answers.value = []
    entries.value = words.map(() => '')
    phase.value = 'test'
    startedAt = performance.now()
    frame = requestAnimationFrame(tick)
  } catch (cause) {
    if (currentGeneration !== generation) return
    error.value = cause.name === 'AbortError' ? '단어 요청 시간이 초과되었습니다. 다시 시도해주세요.' : cause.message
    phase.value = 'setup'
  } finally {
    clearTimeout(timeout)
  }
}

function submit() {
  cancelAnimationFrame(frame)
  elapsed.value = performance.now() - startedAt
  answers.value = questions.value.map((question, index) => {
    const entered = entries.value[index].trim()
    return { ...question, entered, correct: entered.toLowerCase() === question.word.trim().toLowerCase() }
  })
  phase.value = 'result'
}
</script>

<template>
  <section class="test-page">
    <h1>영단어테스트</h1>
    <p class="intro">뜻을 보고 알맞은 영단어를 입력해 보세요.</p>
    <div v-if="!auth.isAuthenticated" class="panel">
      <h2>로그인이 필요해요</h2><p>회원 단어장으로 테스트할 수 있습니다.</p>
      <a class="button" :href="googleLoginUrl">구글로 로그인</a>
    </div>
    <div v-else-if="phase === 'setup' || phase === 'loading'" class="panel">
      <h2>테스트 준비</h2>
      <p>테스트할 단어 개수를 정해주세요. 보유한 단어가 적으면 가져온 단어만큼 진행합니다.</p>
      <form @submit.prevent="start">
        <label for="test-count">단어 개수 (10~100개)</label>
        <input id="test-count" v-model.number="count" type="number" min="10" max="100" step="1" required :disabled="phase === 'loading'">
        <p v-if="error" class="error" role="alert">{{ error }}</p>
        <button :disabled="phase === 'loading'">{{ phase === 'loading' ? '단어를 불러오는 중…' : '테스트 시작' }}</button>
      </form>
      <RouterLink class="text-link" :to="{ name: 'vocabulary' }">단어장으로 가기</RouterLink>
    </div>
    <div v-else-if="phase === 'test'" class="panel">
      <div class="test-heading"><h2>테스트 문제</h2><p class="timer">걸린 시간 <strong>{{ formattedTime }}</strong></p></div>
      <form @submit.prevent="submit">
        <div class="table-scroll"><table class="test-table"><thead><tr><th scope="col">번호</th><th scope="col">뜻</th><th scope="col">영단어</th></tr></thead>
          <tbody><tr v-for="(question, index) in questions" :key="index"><td>{{ index + 1 }}</td><td class="meaning">{{ question.meaning }}</td><td><input v-model="entries[index]" :aria-label="`${index + 1}번 영단어 답안`" autocomplete="off"></td></tr></tbody>
        </table></div>
        <button class="submit-button">답안 제출</button>
      </form>
      <button type="button" class="secondary" @click="reset">테스트 그만두기</button>
    </div>
    <div v-else class="panel" aria-live="polite">
      <h2>테스트 완료!</h2><p>점수: {{ score }}점 ({{ questions.length }}개 중 {{ correctCount }}개 정답) · 걸린 시간: {{ formattedTime }}</p>
      <div class="table-scroll"><table class="test-table"><thead><tr><th scope="col">번호</th><th scope="col">뜻</th><th scope="col">내 답</th><th scope="col">정답</th><th scope="col">결과</th></tr></thead>
        <tbody><tr v-for="(item, index) in answers" :key="index"><td>{{ index + 1 }}</td><td class="meaning">{{ item.meaning }}</td><td>{{ item.entered || '미입력' }}</td><td>{{ item.word }}</td><td>{{ item.correct ? '맞힘' : '틀림' }}</td></tr></tbody>
      </table></div>
      <button type="button" @click="reset">다시 테스트하기</button>
    </div>
  </section>
</template>

<style scoped>
.test-page{max-width:720px;margin:0 auto;padding:28px 0 64px}h1{margin:0;font-size:24px}.intro,.panel p{color:var(--muted);line-height:1.8}.intro{margin-bottom:28px}.panel{padding:32px;border:1px solid var(--line);border-radius:8px;background:var(--paper);overflow-wrap:anywhere}.panel h2{margin:0 0 16px;font-size:20px}.panel .meaning{white-space:pre-wrap;color:var(--ink);font-size:20px;font-weight:600}.progress{font-size:13px}label{display:block;margin:20px 0 8px;font-size:13px;font-weight:700}input{display:block;width:100%;max-width:360px;min-height:44px;margin-bottom:16px;padding:10px 12px;border:1px solid var(--line);background:white;font:inherit}button,.button{display:inline-flex;align-items:center;justify-content:center;min-height:44px;padding:10px 18px;border:1px solid var(--green);border-radius:6px;background:var(--green);color:white;font:inherit;font-size:13px;cursor:pointer;text-decoration:none}button:disabled{opacity:.6;cursor:wait}button.secondary{margin-top:12px;background:var(--paper);color:var(--green)}button:focus-visible,.button:focus-visible,input:focus-visible,.text-link:focus-visible{outline:3px solid var(--orange);outline-offset:3px}.text-link{display:inline-block;margin:20px 0 0 16px;color:var(--green);font-size:13px}.panel .error{color:#a54436}.results{padding:0;list-style:none}.results li{padding:12px 0;border-bottom:1px solid var(--line);line-height:1.6;white-space:pre-wrap}.results span{float:right;color:var(--green);font-size:12px}@media(max-width:520px){.panel{padding:24px}input{font-size:16px}}
.test-heading{display:flex;align-items:baseline;justify-content:space-between;gap:16px}.test-heading .timer{margin:0;color:var(--green);font-variant-numeric:tabular-nums;white-space:nowrap}.table-scroll{overflow-x:auto;border:1px solid var(--line)}.test-table{width:100%;border-collapse:collapse;table-layout:fixed;font-size:13px}.test-table th,.test-table td{padding:12px;border-bottom:1px solid var(--line);text-align:left;overflow-wrap:anywhere}.test-table th{background:var(--mint);color:var(--green)}.test-table th:first-child{width:56px}.test-table tr:last-child td{border-bottom:0}.test-table .meaning{white-space:pre-wrap}.test-table input{width:100%;max-width:none;margin:0}.submit-button{margin-top:18px}@media(max-width:600px){.panel{padding:20px 12px}.test-table th,.test-table td{padding:8px 5px}.test-table th:first-child{width:38px}.test-table input{padding:8px 5px}.test-heading{flex-wrap:wrap}.test-table{font-size:12px}}
</style>
