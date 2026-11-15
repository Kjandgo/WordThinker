import './assets/main.css'
import './assets/responsive.css'
import './assets/interactions.css'

import { createApp, ref } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { useAuthStore } from '@/stores/auth'

const app = createApp(App)

app.use(createPinia())
app.use(router)
const authReady = ref(false)
app.provide('authReady', authReady)

// 콜백에서는 해당 페이지가 발급을 담당한다.
router.isReady().then(async () => {
  const isCallback = router.currentRoute.value.name === 'oauth-callback'
  const restoring = isCallback ? Promise.resolve() : useAuthStore().refresh()
  if (isCallback) authReady.value = true
  app.mount('#app')
  await restoring
  authReady.value = true
})
