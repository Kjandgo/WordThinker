import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import { reactive, ref } from 'vue'

const source = (await readFile(new URL('../src/services/authNavigation.js', import.meta.url), 'utf8'))
  .replace("'vue'", JSON.stringify(import.meta.resolve('vue')))
const { watchRefreshFailures } = await import(`data:text/javascript;base64,${Buffer.from(source).toString('base64')}`)
const auth = reactive({ refreshFailure: null, loggingOut: false })
const route = ref({ name: 'home' })
const navigations = []
const router = { currentRoute: route, replace: destination => { navigations.push(destination) } }
const stop = watchRefreshFailures(auth, router)
function fail(code, wasAuthenticated = false) {
  auth.refreshFailure = { code, wasAuthenticated }
}

fail('REFRESH_TOKEN_NOT_EXISTS')
assert.equal(navigations.length, 0, '일반 비회원은 이동하지 않는다')
fail('INVALID_REFRESH_TOKEN')
assert.deepEqual(navigations.pop(), { name: 'refresh-failed' })
fail('REFRESH_TOKEN_NOT_EXISTS', true)
assert.deepEqual(navigations.pop(), { name: 'refresh-failed' })
route.value = { name: 'oauth-callback' }
fail('REFRESH_TOKEN_NOT_EXISTS')
assert.deepEqual(navigations.pop(), { name: 'refresh-failed' })
route.value = { name: 'refresh-failed' }
fail('INVALID_REFRESH_TOKEN')
assert.equal(navigations.length, 0)
route.value = { name: 'vocabulary' }
auth.loggingOut = true
fail('INVALID_REFRESH_TOKEN')
assert.equal(navigations.length, 0)
auth.loggingOut = false
fail('OTHER_ERROR', true)
assert.equal(navigations.length, 0)
stop()
console.log('PASS: invalid and missing refresh token navigation, guest, callback, logout and loop handling')
