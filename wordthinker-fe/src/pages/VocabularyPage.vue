<script setup>
import { ref, watch } from 'vue'
import VocabularyStats from '@/components/vocabulary/VocabularyStats.vue'
import WordCollection from '@/components/vocabulary/WordCollection.vue'
import WordFormModal from '@/components/vocabulary/WordFormModal.vue'
import DeleteWordModal from '@/components/vocabulary/DeleteWordModal.vue'
import StudyModal from '@/components/vocabulary/StudyModal.vue'
import { useVocabulary } from '@/composables/useVocabulary'

const vocabulary = useVocabulary()
const formOpen = ref(false)
const studyOpen = ref(false)
const editingWord = ref(null)
const deletingWord = ref(null)
const deleteError = ref('')
const formError = ref('')

watch(vocabulary.session, () => {
  formOpen.value = false
  studyOpen.value = false
  editingWord.value = null
  deletingWord.value = null
  deleteError.value = ''
  formError.value = ''
}, { flush: 'sync' })

async function saveWord(value) {
  formError.value = ''
  if (await vocabulary.saveWord(value, editingWord.value?.id)) formOpen.value = false
  else if (formOpen.value) {
    formError.value = vocabulary.error.value
    vocabulary.error.value = ''
  }
}

function openForm(word = null) {
  if (vocabulary.loading.value || vocabulary.saving.value) return
  editingWord.value = word
  formError.value = ''
  formOpen.value = true
}

function requestDelete(word) {
  if (vocabulary.loading.value || vocabulary.saving.value) return
  deletingWord.value = word
  deleteError.value = ''
}

async function confirmDelete() {
  if (!deletingWord.value || vocabulary.saving.value) return
  const word = deletingWord.value
  deleteError.value = ''
  const removed = await vocabulary.removeWord(word)
  if (deletingWord.value !== word) return
  if (removed) {
    deletingWord.value = null
    if (editingWord.value?.id === word.id) formOpen.value = false
  } else deleteError.value = vocabulary.error.value || '단어를 삭제하지 못했습니다. 다시 시도해 주세요.'
}
</script>

<template>
  <div class="vocabulary-heading">
    <h1>영단어장</h1>
    <div class="vocabulary-actions">
      <button class="secondary" :disabled="vocabulary.loading.value || !vocabulary.visibleWords.value.length" @click="studyOpen = true">플래시카드 학습 →</button>
    </div>
  </div>
  <div>
  <p v-if="vocabulary.error.value" role="alert">{{ vocabulary.error.value }}</p>
  <button v-if="vocabulary.error.value" class="reload-button" type="button" :disabled="vocabulary.loading.value || vocabulary.saving.value" @click="vocabulary.reload">목록 다시 불러오기</button>
  <VocabularyStats
    :total="vocabulary.words.value.length"
    :learned="vocabulary.learnedCount.value"
    :progress="vocabulary.progress.value"
    :member="vocabulary.member.value"
  />
  <WordCollection
    v-model:search="vocabulary.search.value"
    v-model:filter="vocabulary.filter.value"
    :words="vocabulary.pageWords.value"
    :result-count="vocabulary.member.value ? vocabulary.resultCount.value : vocabulary.visibleWords.value.length"
    :member="vocabulary.member.value"
    :loading="vocabulary.loading.value"
    v-model:page="vocabulary.page.value"
    v-model:page-size="vocabulary.pageSize.value"
    v-model:sort="vocabulary.sort.value"
    v-model:direction="vocabulary.direction.value"
    :total-pages="vocabulary.totalPages.value"
    :total="vocabulary.words.value.length"
    @add="openForm()"
    @edit="openForm"
    @remove="requestDelete"
    @toggle="vocabulary.toggleLearned"
  />
  </div>
  <Transition name="word-form" mode="out-in" @before-leave="element => { element.inert = true }">
  <WordFormModal
    v-if="formOpen"
    :key="editingWord?.id ?? 'new-word'"
    :word="editingWord"
    :saving="vocabulary.saving.value"
    :server-error="formError"
    :words="vocabulary.words.value"
    @close="formOpen = false"
    @save="saveWord"
  />
  </Transition>
  <DeleteWordModal
    v-if="deletingWord"
    :word="deletingWord"
    :deleting="vocabulary.saving.value"
    :error="deleteError"
    @close="deletingWord = null"
    @confirm="confirmDelete"
  />
  <StudyModal
    v-if="studyOpen && vocabulary.visibleWords.value.length"
    :words="vocabulary.visibleWords.value"
    @close="studyOpen = false"
    @toggle="vocabulary.toggleLearned"
  />
</template>

<style scoped>
.vocabulary-loading{min-height:300px;display:grid;place-items:center;border-top:1px solid var(--line);color:var(--muted);font-size:14px}
.vocabulary-fade-enter-active,.vocabulary-fade-leave-active{transition:opacity 180ms ease}
.vocabulary-fade-enter-from,.vocabulary-fade-leave-to{opacity:0}
@media(prefers-reduced-motion:reduce){.vocabulary-fade-enter-active,.vocabulary-fade-leave-active{transition:none}}
.word-form-enter-active,.word-form-leave-active{transition:opacity 180ms ease,transform 180ms ease}
.word-form-enter-from,.word-form-leave-to{opacity:0;transform:translateY(12px)}
.word-form-leave-active{pointer-events:none}
@media(prefers-reduced-motion:reduce){.word-form-enter-active,.word-form-leave-active{transition:none}.word-form-enter-from,.word-form-leave-to{transform:none}}
.reload-button{min-height:44px;max-width:100%;margin:0 0 20px;padding:10px 16px;border:1px solid var(--green);border-radius:6px;background:var(--paper);color:var(--green);font-size:12px;font-weight:600;line-height:1.5}
.reload-button:hover:not(:disabled){background:var(--mint)}
.reload-button:focus-visible{outline:2px solid var(--orange);outline-offset:3px}
.reload-button:disabled{opacity:.5;cursor:not-allowed}
.vocabulary-heading{display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:16px;padding:28px 0}
.vocabulary-heading h1{margin:0;font-size:24px;font-weight:600;letter-spacing:-.8px}
.vocabulary-actions{display:flex;flex-wrap:wrap;gap:10px}
.vocabulary-actions button{min-height:44px;padding:10px 16px;border-radius:6px;font-size:12px;font-weight:600}
.vocabulary-actions button:focus-visible{outline:2px solid var(--orange);outline-offset:3px}
@media(max-width:520px){.vocabulary-heading{align-items:flex-start;flex-direction:column}.vocabulary-actions{width:100%}.vocabulary-actions button{flex:1;padding:10px}}
</style>
