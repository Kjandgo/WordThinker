<script setup>
import axios from 'axios';
async function link(){


    try {
        const response = await axios.get(
            'http://localhost:8080/health',
            {},
            {
                withCredentials: true
            }
        );

        console.log(response.data)

    } catch (error) {
        console.error('접근 실패', error);
    }
    console.log('request test');
    
}
function func(){
  console.log('oauth request')
  window.location.href =
    "http://localhost:8080/oauth2/authorization/google";
}
</script>

<template>
  <h1>You did it!</h1>
  <button @click="link">연결 테스트</button>
  <button @click="func">버튼</button>
</template>

<style scoped></style>

