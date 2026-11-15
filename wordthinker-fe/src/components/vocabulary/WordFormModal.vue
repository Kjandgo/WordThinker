<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'

const props = defineProps({ word: Object, words: Array, saving: Boolean })
const emit = defineEmits(['close', 'save'])
const dialog = ref(null)
const form = ref(props.word ? { word: props.word.word, meaning: props.word.meaning, example: props.word.example } : { word: '', meaning: '', example: '' })
const error = ref('')
let returnFocus

onMounted(() => {
  returnFocus = document.activeElement
  dialog.value.show()
})
onBeforeUnmount(() => {
  if (returnFocus?.isConnected) returnFocus.focus()
})

function closeDialog() {
  if (props.saving) return
  emit('close')
}

function submit() {
  if (props.saving) return
  const value = Object.fromEntries(Object.entries(form.value).map(([key, text]) => [key, text.trim()]))
  if (!value.word || !value.meaning) return error.value = '영단어와 뜻을 모두 입력해주세요.'
  if (props.words.some(item => item.id !== props.word?.id && item.word.toLowerCase() === value.word.toLowerCase())) return error.value = '이미 저장된 단어입니다.'
  emit('save', value)
}
</script>

<template>
  <dialog ref="dialog" class="word-dialog" aria-labelledby="word-dialog-title" aria-describedby="word-dialog-description" @cancel.prevent="closeDialog" @keydown.esc.stop.prevent="closeDialog">
    <form class="modal" @submit.prevent="submit">
      <button type="button" class="close" aria-label="대화상자 닫기" @click="closeDialog">×</button>
      <small>{{ word ? 'EDIT WORD' : 'NEW WORD' }}</small>
      <h2 id="word-dialog-title">{{ word ? '단어 수정' : '새 단어 추가' }}</h2>
      <p id="word-dialog-description">기억하고 싶은 단어와 의미를 적어주세요.</p>
      <label>영단어 <b>*</b><input v-model="form.word" autofocus placeholder="예: serendipity"></label>
      <label>뜻 <b>*</b><input v-model="form.meaning" placeholder="예: 뜻밖의 행운"></label>
      <label>예문 <span>(선택)</span><textarea v-model="form.example" rows="3" placeholder="예: It was pure serendipity that we met."></textarea></label>
      <p v-if="error" class="error" role="alert">{{ error }}</p>
      <div class="modal-actions"><button type="button" :disabled="saving" @click="closeDialog">취소</button><button :disabled="saving" :aria-busy="saving">{{ saving ? '저장 중…' : '저장하기' }}</button></div>
    </form>
  </dialog>
</template>

<style scoped>
.word-dialog { position: fixed; inset: auto 24px 24px auto; z-index: 9; width: min(480px, calc(100% - 32px)); max-width: none; max-height: calc(100dvh - 48px); margin: 0; padding: 0; border: 1px solid var(--line); border-radius: 12px; color: var(--ink); background: var(--paper); box-shadow: 0 12px 40px #17201c26; overflow-y: auto; }
@media(max-width:520px) { .word-dialog { right: 16px; bottom: 16px; max-height: calc(100dvh - 32px); } }
.modal { width: 100%; margin: 0; box-shadow: none; }
.word-dialog button:focus-visible,.word-dialog input:focus-visible,.word-dialog textarea:focus-visible { outline: 2px solid var(--green); outline-offset: 2px; }
@media (max-width: 600px) {
  .word-dialog { inset: auto 12px 12px; width: auto; max-height: calc(100dvh - 24px); }
  .modal { padding: 36px 20px 20px; }
}
</style>
