import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import { createPinia, setActivePinia } from 'pinia'

const asModule = (source) => `data:text/javascript;base64,${Buffer.from(source).toString('base64')}`
const serviceSource = (await readFile(new URL('../src/services/auth.js', import.meta.url), 'utf8'))
  .replace('import.meta.env.VITE_BACKEND_URL', 'undefined')
const storeSource = (await readFile(new URL('../src/stores/auth.js', import.meta.url), 'utf8'))
  .replace("'vue'", JSON.stringify(import.meta.resolve('vue')))
  .replace("'pinia'", JSON.stringify(import.meta.resolve('pinia')))
  .replace("'@/services/auth'", JSON.stringify(asModule(serviceSource)))
const storeModule = asModule(storeSource)
const { useAuthStore } = await import(storeModule)
const apiSource = (await readFile(new URL('../src/services/api.js', import.meta.url), 'utf8'))
  .replace("'@/services/auth'", JSON.stringify(asModule(serviceSource)))
  .replace("'@/stores/auth'", JSON.stringify(storeModule))
const { apiFetch } = await import(asModule(apiSource))
const originalFetch = globalThis.fetch
// Unsigned fixture for frontend state checks only; never sent to a real server.
const expiredToken = [
  Buffer.from(JSON.stringify({ alg: 'none', typ: 'JWT' })).toString('base64url'),
  Buffer.from(JSON.stringify({ sub: 'test-user', exp: 1 })).toString('base64url'),
  '',
].join('.')

function expiredSession() {
  setActivePinia(createPinia())
  const auth = useAuthStore()
  auth.accessToken = expiredToken
  auth.memberInfo = { name: '테스트 사용자' }
  return auth
}

try {
  let calls = 0
  globalThis.fetch = async (url, options) => {
    calls += 1
    assert.equal(url, 'http://localhost:8080/api/auth/refresh')
    assert.equal(options.method, 'POST')
    assert.equal(options.credentials, 'include')
    assert.equal(options.headers?.Authorization, undefined)
    return { ok: true, json: async () => ({ accessToken: 'renewed-mock-token', memberInfo: { name: '테스트 사용자' } }) }
  }
  const auth = expiredSession()
  assert.equal(auth.isAuthenticated, true)
  assert.equal(calls, 0)
  console.log('Observed limitation: token expiry alone does not refresh until an API response or explicit refresh.')

  const first = auth.refresh()
  const second = auth.refresh()
  assert.deepEqual(await Promise.all([first, second]), [true, true])
  assert.equal(calls, 1)
  assert.equal(auth.accessToken, 'renewed-mock-token')
  assert.equal(auth.isAuthenticated, true)
  assert.equal(auth.loading, false)
  assert.equal(auth.error, '')
  console.log('PASS: explicit refresh replaces expired token; concurrent refresh shares one cookie request.')

  for (const status of [401, 403]) {
    const rejected = expiredSession()
    let attempts = 0
    globalThis.fetch = async () => {
      attempts += 1
      return { ok: false, status }
    }
    assert.equal(await rejected.refresh(), false)
    assert.equal(attempts, 1)
    assert.equal(rejected.accessToken, '')
    assert.equal(rejected.memberInfo, null)
    assert.equal(rejected.isAuthenticated, false)
    assert.equal(rejected.loading, false)
    assert.match(rejected.error, /다시 로그인/)
    console.log(`PASS: refresh ${status} clears session and reports sign-in required without retry loop.`)
  }
  for (const [code, loggedIn] of [['INVALID_REFRESH_TOKEN', false], ['REFRESH_TOKEN_NOT_EXISTS', true]]) {
    const session = expiredSession()
    if (!loggedIn) session.accessToken = ''
    globalThis.fetch = async () => Response.json({ errorCode: code }, { status: 401 })
    assert.equal(await session.refresh(), false)
    assert.deepEqual(session.refreshFailure, { code, wasAuthenticated: loggedIn })
    assert.equal(session.isAuthenticated, false)
  }
  console.log('PASS: refresh rejection records the server code and previous session state.')
  const expired = (code = 'ACCESS_TOKEN_EXPIRED') => Response.json({ errorCode: code }, { status: 401 })
  for (const code of ['ACCESS_TOKEN_EXPIRED']) {
    const session = expiredSession()
    const attempts = []
    let refreshes = 0
    globalThis.fetch = async (input, options) => {
      if (typeof input === 'string') {
        assert.equal(input, 'http://localhost:8080/api/auth/refresh')
        assert.equal(options.credentials, 'include')
        refreshes += 1
        return Response.json({ accessToken: 'fresh-token', memberInfo: { name: '테스트 사용자' } })
      }
      assert.equal(input.url, 'http://localhost:8080/api/test-only')
      assert.equal(input.method, 'POST')
      assert.equal(input.headers.get('X-Test'), 'kept')
      assert.equal(await input.text(), '{"word":"example"}')
      attempts.push(input.headers.get('Authorization'))
      return attempts.length === 1 ? expired(code) : Response.json({ saved: true })
    }
    const result = await apiFetch('/api/test-only', { method: 'POST', headers: { 'X-Test': 'kept', 'Content-Type': 'application/json' }, body: '{"word":"example"}' })
    assert.deepEqual(await result.json(), { saved: true })
    assert.deepEqual(attempts, [`Bearer ${expiredToken}`, 'Bearer fresh-token'])
    assert.equal(refreshes, 1)
    assert.equal(session.accessToken, 'fresh-token')
    console.log(`PASS: ${code} refreshes and replays original body, headers, method with new token.`)
  }

  expiredSession()
  let refreshes = 0
  let retries = 0
  globalThis.fetch = async (input) => {
    if (typeof input === 'string') {
      refreshes += 1
      await new Promise(resolve => setTimeout(resolve, 10))
      return Response.json({ accessToken: 'shared-token' })
    }
    if (input.headers.get('Authorization') === 'Bearer shared-token') {
      retries += 1
      return Response.json({ ok: true })
    }
    return expired()
  }
  const concurrent = await Promise.all([apiFetch('/api/test-only'), apiFetch('/api/test-only')])
  assert.equal(concurrent.every(result => result.ok), true)
  assert.equal(refreshes, 1)
  assert.equal(retries, 2)
  console.log('PASS: concurrent expired API responses share one refresh.')

  const lateSession = expiredSession()
  let lateCalls = 0
  globalThis.fetch = async (input) => {
    assert.ok(input instanceof Request, 'A late 401 must not trigger another refresh')
    lateCalls += 1
    if (lateCalls === 1) {
      lateSession.accessToken = 'already-renewed-token'
      return expired()
    }
    assert.equal(input.headers.get('Authorization'), 'Bearer already-renewed-token')
    return Response.json({ ok: true })
  }
  assert.equal((await apiFetch('/api/test-only')).ok, true)
  assert.equal(lateCalls, 2)
  console.log('PASS: late expired response reuses a token already refreshed by another request.')

  for (const [status, body] of [[401, { errorCode: 'ACCESS_TOKEN_INVALID' }], [403, { errorCode: 'ACCESS_TOKEN_EXPIRED' }], [401, null]]) {
    expiredSession()
    let calls = 0
    globalThis.fetch = async () => {
      calls += 1
      return body ? Response.json(body, { status }) : new Response('not JSON', { status })
    }
    const result = await apiFetch('/api/test-only')
    assert.equal(result.status, status)
    assert.equal(calls, 1)
    assert.equal(await result.text(), body ? JSON.stringify(body) : 'not JSON')
  }
  console.log('PASS: other errors do not refresh and original response body remains readable.')

  for (const refreshFails of [false, true]) {
    const session = expiredSession()
    let protectedCalls = 0
    let refreshCalls = 0
    globalThis.fetch = async (input) => {
      if (typeof input === 'string') {
        refreshCalls += 1
        return refreshFails ? new Response(null, { status: 401 }) : Response.json({ accessToken: 'still-rejected-token' })
      }
      protectedCalls += 1
      return expired()
    }
    assert.equal((await apiFetch('/api/test-only')).status, 401)
    assert.equal(refreshCalls, 1)
    assert.equal(protectedCalls, refreshFails ? 1 : 2)
    if (refreshFails) assert.equal(session.isAuthenticated, false)
  }
  console.log('PASS: refresh failure clears session; repeated expired response stops after one retry.')

  expiredSession()
  const cancellation = new AbortController()
  let protectedCalls = 0
  globalThis.fetch = async (input) => {
    if (typeof input === 'string') {
      cancellation.abort()
      return Response.json({ accessToken: 'fresh-token' })
    }
    protectedCalls += 1
    return expired()
  }
  await assert.rejects(apiFetch('/api/test-only', { signal: cancellation.signal }), { name: 'AbortError' })
  assert.equal(protectedCalls, 1)
  await assert.rejects(apiFetch('https://other.example/api/test'), TypeError)
  console.log('PASS: cancelled requests are not replayed; external URLs are rejected.')
  console.log('Scope: mocked backend responses and real API client/Pinia store; server JWT validation not tested.')
} finally {
  globalThis.fetch = originalFetch
}
