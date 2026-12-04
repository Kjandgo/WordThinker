import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import { parse, compileScript } from '@vue/compiler-sfc'
import { createSSRApp, nextTick, reactive } from 'vue'
import { renderToString } from '@vue/server-renderer'

const moduleUrl = source => `data:text/javascript;base64,${Buffer.from(source).toString('base64')}`
async function compilePage(path, id) {
  const { descriptor, errors } = parse(await readFile(new URL(path, import.meta.url), 'utf8'))
  assert.deepEqual(errors, [])
  return compileScript(descriptor, { id, inlineTemplate: true }).content
    .replaceAll('from "vue"', `from ${JSON.stringify(import.meta.resolve('vue'))}`)
    .replaceAll("from 'vue'", `from ${JSON.stringify(import.meta.resolve('vue'))}`)
    .replace("import { googleLoginUrl } from '@/services/auth'", "const googleLoginUrl = 'https://example.test/login'")
}

const failureSource = (await compilePage('../src/pages/RefreshFailedPage.vue', 'failure'))
  .replace("import { RouterLink } from 'vue-router'", "const RouterLink = { props: ['to'], template: '<a><slot /></a>' }")
const callbackSource = (await compilePage('../src/pages/OAuthCallbackPage.vue', 'callback'))
  .replace("import { useRoute, useRouter } from 'vue-router'", 'const useRoute = () => globalThis.__callbackRoute; const useRouter = () => globalThis.__callbackRouter')
  .replace("import { useAuthStore } from '@/stores/auth'", 'const useAuthStore = () => globalThis.__callbackAuth')
  .replace("import RefreshFailedPage from '@/pages/RefreshFailedPage.vue'", `import RefreshFailedPage from ${JSON.stringify(moduleUrl(failureSource))}`)
const { default: Callback } = await import(moduleUrl(callbackSource))

let refreshes = 0
const destinations = []
globalThis.__callbackAuth = reactive({ loading: false, error: '', refresh: async () => { refreshes++; return true }, cancelRefresh() {} })
globalThis.__callbackRouter = { replace: async destination => { destinations.push(destination) } }
globalThis.__callbackRoute = reactive({ query: { error: 'LOGIN_FAILED' } })
function makeApp() {
  const app = createSSRApp(Callback)
  app.component('RouterLink', { template: '<a><slot /></a>' })
  return app
}
let html = await renderToString(makeApp())
assert.match(html, /서버 오류로 로그인하지 못했어요/)
assert.match(html, /구글로 다시 로그인/)
assert.match(html, /비회원으로 단어장 이용하기/)
assert.equal(refreshes, 0)
assert.deepEqual(destinations, [])

globalThis.__callbackRoute = reactive({ query: {} })
html = await renderToString(makeApp())
await nextTick()
assert.match(html, /구글 로그인/)
assert.equal(refreshes, 1)
assert.deepEqual(destinations, [{ name: 'vocabulary' }])

delete globalThis.__callbackAuth
delete globalThis.__callbackRouter
delete globalThis.__callbackRoute
console.log('PASS: failed callback renders server error without refresh; normal callback refreshes and navigates')
