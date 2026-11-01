<script setup>

function link(){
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

