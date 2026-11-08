<script setup>
import { ref } from 'vue'
import VocabularyStats from '@/components/vocabulary/VocabularyStats.vue'
import WordCollection from '@/components/vocabulary/WordCollection.vue'
import WordFormModal from '@/components/vocabulary/WordFormModal.vue'
import StudyModal from '@/components/vocabulary/StudyModal.vue'
import { useVocabulary } from '@/composables/useVocabulary'

const vocabulary = useVocabulary()
const formOpen = ref(false)
const studyOpen = ref(false)
const editingWord = ref(null)

function openForm(word = null) {
  editingWord.value = word
  formOpen.value = true
}
</script>

<template>
  <div class="vocabulary-heading">
    <h1>영단어장</h1>
    <div class="vocabulary-actions">
      <button class="secondary" :disabled="!vocabulary.visibleWords.value.length" @click="studyOpen = true">플래시카드 학습 →</button>
    </div>
  </div>
  <VocabularyStats
    :total="vocabulary.words.value.length"
    :learned="vocabulary.learnedCount.value"
    :progress="vocabulary.progress.value"
  />
  <WordCollection
    v-model:search="vocabulary.search.value"
    v-model:filter="vocabulary.filter.value"
    :words="vocabulary.visibleWords.value"
    :total="vocabulary.words.value.length"
    @add="openForm()"
    @edit="openForm"
    @remove="vocabulary.removeWord"
    @toggle="vocabulary.toggleLearned"
  />
  <WordFormModal
    v-if="formOpen"
    :key="editingWord?.id ?? 'new-word'"
    :word="editingWord"
    :words="vocabulary.words.value"
    @close="formOpen = false"
    @save="vocabulary.saveWord($event, editingWord?.id); formOpen = false"
  />
  <StudyModal
    v-if="studyOpen && vocabulary.visibleWords.value.length"
    :words="vocabulary.visibleWords.value"
    @close="studyOpen = false"
    @toggle="vocabulary.toggleLearned"
  />
</template>

<style scoped>
.vocabulary-heading{display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:16px;padding:28px 0}
.vocabulary-heading h1{margin:0;font-size:24px;font-weight:600;letter-spacing:-.8px}
.vocabulary-actions{display:flex;flex-wrap:wrap;gap:10px}
.vocabulary-actions button{min-height:44px;padding:10px 16px;border-radius:6px;font-size:12px;font-weight:600}
.vocabulary-actions button:focus-visible{outline:2px solid var(--orange);outline-offset:3px}
@media(max-width:520px){.vocabulary-heading{align-items:flex-start;flex-direction:column}.vocabulary-actions{width:100%}.vocabulary-actions button{flex:1;padding:10px}}
</style>
