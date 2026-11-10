import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import { createPinia, setActivePinia } from 'pinia'

const asModule = (source) => `data:text/javascript;base64,${Buffer.from(source).toString('base64')}`
const service = (await readFile(new URL('../src/services/auth.js', import.meta.url), 'utf8'))
  .replace('import.meta.env.VITE_BACKEND_URL', 'undefined')
const store = (await readFile(new URL('../src/stores/auth.js', import.meta.url), 'utf8'))
  .replace("'vue'", JSON.stringify(import.meta.resolve('vue')))
  .replace("'pinia'", JSON.stringify(import.meta.resolve('pinia')))
  .replace("'@/services/auth'", JSON.stringify(asModule(service)))
const { useAuthStore } = await import(asModule(store))
const originalFetch = globalThis.fetch
function session() {
  setActivePinia(createPinia())
  const auth = useAuthStore()
  auth.accessToken = 'mock-token'
  auth.memberInfo = { name: '테스트' }
  return auth
}
try {
  const auth = session()
  let complete
  let calls = 0
  globalThis.fetch = async (url, options) => {
    calls++
    assert.equal(url, 'http://localhost:8080/api/auth/logout')
    assert.equal(options.method, 'POST')
    assert.equal(options.credentials, 'include')
    assert.equal(options.headers.Authorization, 'Bearer mock-token')
    return new Promise(resolve => { complete = resolve })
  }
  const pending = auth.logout()
  assert.equal(auth.loggingOut, true)
  assert.equal(await auth.logout(), false)
  assert.equal(await auth.refresh(), false)
  assert.equal(calls, 1)
  complete({ ok: true, status: 204 })
  assert.equal(await pending, true)
  assert.equal(auth.accessToken, '')
  assert.equal(auth.memberInfo, null)
  assert.equal(auth.loggingOut, false)

  for (const status of [401, 403, 500]) {
    const failed = session()
    globalThis.fetch = async () => ({ ok: false, status })
    assert.equal(await failed.logout(), false)
    assert.equal(failed.accessToken, 'mock-token')
    assert.ok(failed.logoutError)
    globalThis.fetch = async () => ({ ok: true, status: 204 })
    assert.equal(await failed.logout(), true)
    assert.equal(failed.logoutError, '')
  }
  const racing = session()
  let finishRefresh
  globalThis.fetch = async url => {
    if (url.endsWith('/refresh')) return new Promise(resolve => { finishRefresh = resolve })
    return { ok: true, status: 204 }
  }
  const refreshing = racing.refresh()
  const loggingOut = racing.logout()
  finishRefresh({ ok: true, json: async () => ({ accessToken: 'renewed' }) })
  await refreshing
  assert.equal(await loggingOut, true)
  assert.equal(racing.isAuthenticated, false)
  console.log('Logout: credentials, 204, duplicate prevention, refresh race, failure retention and retry passed')
} finally {
  globalThis.fetch = originalFetch
}
