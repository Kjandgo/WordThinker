<script setup>
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';
// import { useAuthStore } from '@/stores/auth';
import axios from 'axios';

const router = useRouter();
// const authStore = useAuthStore();

onMounted(async () => {
    try {
        const response = await axios.post(
            'http://localhost:8080/auth/refresh',
            {},
            {
                withCredentials: true
            }
        );

        // Access Token을 Pinia에 저장
        // authStore.setAccessToken(
        //     response.data.accessToken
        // );

        console.log('Access Token 발급 성공');

        // 메인 페이지로 이동
        await router.replace('/');

    } catch (error) {
        console.error('Access Token 발급 실패', error);

        await router.replace('/');
    }
});
</script>

<template>
    <div>
        로그인 처리 중...
    </div>
</template>