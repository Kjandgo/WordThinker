<script setup>
defineProps({ total: Number, learned: Number, progress: Number, member: Boolean })
</script>
<template>
  <section class="stats">
    <div><small>{{ member ? '현재 페이지 단어' : '저장한 단어' }}</small><strong>{{ total }}</strong><span> words</span></div>
    <div><small>{{ member ? '현재 페이지 외운 단어' : '외운 단어' }}</small><strong>{{ learned }}</strong><span> learned</span></div>
    <div class="progress"><section><small>{{ member ? '현재 페이지 학습 진행률' : '학습 진행률' }}</small><strong>{{ progress }}%</strong></section><i><b :style="{width: progress + '%'}"></b></i></div>
  </section>
</template>
