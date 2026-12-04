import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'

const source = (await readFile(new URL('../src/services/auth.js', import.meta.url), 'utf8'))
  .replace('import.meta.env.VITE_BACKEND_URL', 'undefined')
const { requestAccessToken } = await import(`data:text/javascript;base64,${Buffer.from(source).toString('base64')}`)
const originalFetch = globalThis.fetch
const signal = new AbortController().signal
try {
  globalThis.fetch = async (url, options) => {
    assert.equal(url, 'http://localhost:8080/api/auth/refresh')
    assert.equal(options.method, 'POST')
    assert.equal(options.credentials, 'include')
    assert.equal(options.signal, signal)
    return { ok: true, json: async () => ({ accessToken: 'mock-token' }) }
  }
  assert.equal((await requestAccessToken(signal)).accessToken, 'mock-token')
  globalThis.fetch = async () => ({ ok: false, status: 401 })
  await assert.rejects(requestAccessToken(signal), /로그인/)
  for (const code of ['INVALID_REFRESH_TOKEN', 'REFRESH_TOKEN_NOT_EXISTS']) {
    globalThis.fetch = async () => Response.json({ errorCode: code }, { status: 401 })
    await assert.rejects(requestAccessToken(signal), { code })
  }
  globalThis.fetch = async () => Response.json({ errorCode: 'INVALID_REFRESH_TOKEN' }, { status: 500 })
  await assert.rejects(requestAccessToken(signal), error => !error.code)
  globalThis.fetch = async () => ({ ok: true, json: async () => ({}) })
  await assert.rejects(requestAccessToken(signal), /응답/)
  globalThis.fetch = async () => { throw new DOMException('Cancelled', 'AbortError') }
  await assert.rejects(requestAccessToken(signal), { name: 'AbortError' })
  console.log('Auth: success, credentials, 401, malformed response, cancellation passed')
} finally {
  globalThis.fetch = originalFetch
}
