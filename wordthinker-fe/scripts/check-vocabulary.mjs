import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import { createRenderer, reactive } from 'vue'

const asModule = source => `data:text/javascript;base64,${Buffer.from(source).toString('base64')}`
const guest = [{ id: 'guest', word: 'guest', meaning: '손님', example: '', learned: false }]
let stored = JSON.stringify(guest)
let reads = 0
let writes = 0
globalThis.localStorage = {
  getItem: () => { reads++; return stored },
  setItem: (key, value) => { assert.equal(key, 'wordy-vocabulary-v1'); writes++; stored = value },
}
globalThis.confirm = () => { throw new Error('브라우저 기본 확인창을 사용하면 안 됩니다.') }
const auth = reactive({ isAuthenticated: false, memberInfo: null })
globalThis.__vocabularyAuth = auth
let fail = false
let resolvePending
const calls = []
let inserted = false
globalThis.__vocabularyRequest = async (action, value) => {
  calls.push({ action, value })
  if (fail) throw new Error('mock server failure')
  if (resolvePending === true) return new Promise(resolve => { resolvePending = resolve })
  if (action === 'insert') inserted = true
  return action === 'select' ? [
    ...(inserted ? [{ id: 42, word: 'remote', meaning: '서버', example: '' }] : []),
    { id: 7, word: 'member', meaning: '회원', example: '' },
  ] : undefined
}
const source = (await readFile(new URL('../src/composables/useVocabulary.js', import.meta.url), 'utf8'))
  .replace("'vue'", JSON.stringify(import.meta.resolve('vue')))
  .replace("import { useAuthStore } from '@/stores/auth'", 'const useAuthStore = () => globalThis.__vocabularyAuth')
  .replace("import { requestWords } from '@/services/words'", 'const requestWords = (...args) => globalThis.__vocabularyRequest(...args)')
const { useVocabulary } = await import(asModule(source))
const renderer = createRenderer({
  createElement: () => ({}), createText: () => ({}), createComment: () => ({}),
  insert() {}, remove() {}, setText() {}, setElementText() {}, patchProp() {},
  parentNode: () => null, nextSibling: () => null,
})
let vocabulary
const app = renderer.createApp({ setup() { vocabulary = useVocabulary(); return () => null } })
app.mount({})
const settle = () => new Promise(resolve => setTimeout(resolve, 0))
assert.equal(vocabulary.words.value[0].word, 'guest')
await vocabulary.saveWord({ word: 'local', meaning: '로컬', example: '' })
assert.equal(writes, 1)
const guestSnapshot = stored
const guestReads = reads
auth.isAuthenticated = true
await settle()
assert.equal(vocabulary.words.value[0].word, 'member')
assert.equal(reads, guestReads)
await vocabulary.saveWord({ word: 'remote', meaning: '서버', example: '' })
assert.equal(calls.at(-2).action, 'insert')
assert.equal(calls.at(-1).action, 'select')
assert.equal(stored, guestSnapshot)
const remote = vocabulary.words.value[0]
assert.equal(remote.id, 42)
assert.equal(await vocabulary.saveWord({ word: 'changed', meaning: '수정', example: '' }, remote.id), true)
assert.equal(calls.at(-1).action, 'update')
assert.equal(calls.at(-1).value.word, 'changed')
assert.equal(calls.at(-1).value.id, 42)
assert.equal(calls.at(-1).value.previousWordDTO, undefined)
assert.equal(remote.word, 'changed')
assert.equal(stored, guestSnapshot)
fail = true
assert.equal(await vocabulary.saveWord({ word: 'failed', meaning: '실패', example: '' }, remote.id), false)
assert.equal(remote.word, 'changed')
assert.equal(await vocabulary.removeWord(remote), false)
assert.equal(vocabulary.words.value.length, 2)
assert.match(vocabulary.error.value, /mock server/)
fail = false
assert.equal(await vocabulary.removeWord(remote), true)
assert.equal(vocabulary.words.value.length, 1)
vocabulary.toggleLearned(vocabulary.words.value[0])
assert.equal(writes, 1)
resolvePending = true
const pending = vocabulary.reload()
auth.isAuthenticated = false
await settle()
assert.equal(vocabulary.words.value[0].word, 'local')
resolvePending([{ word: 'stale', meaning: '오래된 응답', example: '' }])
await pending
assert.equal(vocabulary.words.value[0].word, 'local')
assert.equal(stored, guestSnapshot)
app.unmount()
delete globalThis.__vocabularyAuth
delete globalThis.__vocabularyRequest
let request
globalThis.__wordsApi = async (path, options) => {
  request = { path, ...options }
  return { ok: true }
}
const serviceSource = (await readFile(new URL('../src/services/words.js', import.meta.url), 'utf8'))
  .replace("import { apiFetch } from '@/services/api'", 'const apiFetch = (...args) => globalThis.__wordsApi(...args)')
const { requestWords } = await import(asModule(serviceSource))
await requestWords('update', {
  id: 42, word: 'after', meaning: '수정 후', example: '', learned: true,
}, new AbortController().signal)
assert.equal(request.path, '/api/words/update')
assert.equal(request.method, 'PUT')
assert.equal(request.headers['Content-Type'], 'application/json')
assert.deepEqual(JSON.parse(request.body), {
  id: 42, word: 'after', meaning: '수정 후', example: '',
})
for (const [action, method] of [['select', 'GET'], ['insert', 'POST'], ['delete', 'DELETE']]) {
  globalThis.__wordsApi = async (path, options) => {
    assert.equal(path, `/api/words/${action}`)
    assert.equal(options.method, method)
    return { ok: true, json: async () => [] }
  }
  await requestWords(action, action === 'select' ? null : { word: 'sample', meaning: '예시', example: '' })
}
globalThis.__wordsApi = async () => ({ ok: true, json: async () => [{ id: 123, word: 'server', meaning: '서버', example: '' }] })
assert.equal((await requestWords('select'))[0].id, 123)
globalThis.__wordsApi = async (path, options) => {
  assert.equal(path, '/api/words/delete')
  assert.equal(JSON.parse(options.body).id, 123)
  return { ok: true }
}
await requestWords('delete', { id: 123, word: 'server', meaning: '서버', example: '', learned: true })
delete globalThis.__wordsApi
console.log('PASS: guest persistence, member storage isolation, server IDs after insert, single DTO update payload, CRUD failures, logout restoration, stale response isolation')
