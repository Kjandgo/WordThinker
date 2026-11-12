import './assets/main.css'
import './assets/responsive.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { useAuthStore } from '@/stores/auth'

const app = createApp(App)

app.use(createPinia())
app.use(router)

// 콜백에서는 해당 페이지가 발급을 담당한다.
router.isReady().then(() => {
  if (router.currentRoute.value.name !== 'oauth-callback') useAuthStore().refresh()
})

app.mount('#app')
