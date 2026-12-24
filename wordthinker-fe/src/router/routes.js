import DefaultLayout from '@/layouts/DefaultLayout.vue'

export const routes = [
  {
    path: '/',
    component: DefaultLayout,
    children: [
      {
        path: '',
        name: 'home',
        component: () => import('@/pages/HomePage.vue'),
        meta: { title: '나만의 영단어장과 플래시카드' },
      },
      {
        path: 'oauth/callback',
        name: 'oauth-callback',
        component: () => import('@/pages/OAuthCallbackPage.vue'),
        meta: { title: '로그인 확인' },
      },
      {
        path: 'auth/refresh-failed',
        name: 'refresh-failed',
        component: () => import('@/pages/RefreshFailedPage.vue'),
        meta: { title: '로그인 확인 실패' },
      },
      {
        path: 'vocabulary',
        name: 'vocabulary',
        component: () => import('@/pages/VocabularyPage.vue'),
        meta: { title: '단어장' },
      },
      {
        path: 'self-test',
        name: 'self-test',
        component: () => import('@/pages/SelfTestPage.vue'),
        meta: { title: '영단어테스트' },
      },
      {
        path: 'word-game',
        name: 'word-game',
        component: () => import('@/pages/ComingSoonPage.vue'),
        props: { title: '영단어게임', description: '단어를 더 즐겁게 익힐 수 있는 게임을 준비하고 있어요.' },
        meta: { title: '영단어게임' },
      },
      {
        path: ':pathMatch(.*)*',
        name: 'not-found',
        component: () => import('@/pages/NotFoundPage.vue'),
        meta: { title: '페이지를 찾을 수 없습니다' },
      },
    ],
  },
]
