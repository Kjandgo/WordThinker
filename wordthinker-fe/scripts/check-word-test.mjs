import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'

const source = (await readFile(new URL('../src/services/wordTest.js', import.meta.url), 'utf8'))
  .replace("import { apiFetch } from '@/services/api'", 'const apiFetch = (...args) => globalThis.__testApi(...args)')
const { requestTestWords } = await import(`data:text/javascript;base64,${Buffer.from(source).toString('base64')}`)
const signal = new AbortController().signal
globalThis.__testApi = async (path, options) => {
  assert.equal(path, '/api/words/wordtest?testRange=25')
  assert.equal(options.method, 'GET')
  assert.equal(options.signal, signal)
  return { ok: true, json: async () => [{ id: 1, word: 'apple', meaning: '사과' }] }
}
assert.deepEqual(await requestTestWords(25, signal), [{ word: 'apple', meaning: '사과' }])
globalThis.__testApi = async () => ({ ok: true, json: async () => [] })
assert.deepEqual(await requestTestWords(10), [])
globalThis.__testApi = async () => ({ ok: true, json: async () => [{ word: 'apple' }] })
await assert.rejects(requestTestWords(10), /형식/)
globalThis.__testApi = async () => ({ ok: false })
await assert.rejects(requestTestWords(10), /불러오지 못했습니다/)
delete globalThis.__testApi
console.log('PASS: test request, empty list, invalid response and server failure')
