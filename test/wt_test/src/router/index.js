import { createRouter, createWebHistory } from 'vue-router';
import OAuthCallback from '@/component/CallBack.vue';

const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/oauth/callback',
            component: OAuthCallback
        },
        {
            path: '/',
            component: () => import('@/component/MainPage.vue')
        },
        // {
        //     path: '/login',
        //     component: () => import('@/views/Login.vue')
        // }
    ]
});

export default router;