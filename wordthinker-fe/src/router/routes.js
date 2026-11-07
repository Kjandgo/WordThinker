import DefaultLayout from '@/layouts/DefaultLayout.vue'

export const routes = [
  {
    path: '/',
    component: DefaultLayout,
    children: [
      { path: '', redirect: { name: 'vocabulary' } },
      {
        path: 'oauth/callback',
        name: 'oauth-callback',
        component: () => import('@/pages/OAuthCallbackPage.vue'),
        meta: { title: '로그인 확인' },
      },
      {
        path: 'vocabulary',
        name: 'vocabulary',
        component: () => import('@/pages/VocabularyPage.vue'),
        meta: { title: '단어장' },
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
