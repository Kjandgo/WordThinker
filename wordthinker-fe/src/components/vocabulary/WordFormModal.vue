<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'

const props = defineProps({ word: Object, words: Array, saving: Boolean, serverError: String })
const emit = defineEmits(['close', 'save'])
const dialog = ref(null)
const form = ref(props.word ? { word: props.word.word, example: props.word.example || '' } : { word: '', example: '' })
const meanings = ref(props.word?.meaning?.split('\n') || [''])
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

async function addMeaning() {
  meanings.value.push('')
  await nextTick()
  dialog.value.querySelector('.meaning-row:last-child input')?.focus()
}

function submit() {
  if (props.saving) return
  error.value = ''
  const value = Object.fromEntries(Object.entries(form.value).map(([key, text]) => [key, text.trim()]))
  value.meaning = meanings.value.map(meaning => meaning.trim()).filter(Boolean).join('\n')
  if (!value.word || !value.meaning) return error.value = '영단어와 뜻을 모두 입력해주세요.'
  if (!/^[a-zA-Z '`~-]+$/.test(value.word) || !/[a-zA-Z]/.test(value.word)) return error.value = "영단어에는 영문자, 띄어쓰기와 -, `, ', ~만 입력해주세요."
  if (props.words.some(item => item.id !== props.word?.id && item.word.toLowerCase() === value.word.toLowerCase())) return error.value = '이미 저장된 단어입니다.'
  emit('save', value)
}
</script>

<template>
  <dialog ref="dialog" class="word-dialog" aria-labelledby="word-dialog-title" @cancel.prevent="closeDialog" @keydown.esc.stop.prevent="closeDialog">
    <form class="modal" @submit.prevent="submit">
      <button type="button" class="close" aria-label="대화상자 닫기" @click="closeDialog">×</button>
      <small>{{ word ? 'EDIT WORD' : 'NEW WORD' }}</small>
      <h2 id="word-dialog-title">{{ word ? '단어 수정' : '새 단어 추가' }}</h2>
      <label>영단어 <b>*</b><input v-model="form.word" autofocus></label>
      <div class="meanings">
        <div v-for="(_, index) in meanings" :key="index" class="meaning-row">
          <label :for="`meaning-${index}`">{{ index === 0 ? '뜻' : `뜻 ${index + 1}` }} <b v-if="index === 0">*</b></label>
          <div class="meaning-controls">
            <input :id="`meaning-${index}`" v-model="meanings[index]" autocomplete="off">
            <button v-if="index === meanings.length - 1" type="button" class="meaning-button" aria-label="뜻 입력란 추가" @click="addMeaning">+</button>
            <button v-else type="button" class="meaning-button" :aria-label="`뜻 ${index + 1} 입력란 삭제`" @click="meanings.splice(index, 1)">−</button>
          </div>
        </div>
      </div>
      <label>예문 <span>(선택)</span><textarea v-model="form.example" rows="3"></textarea></label>
      <p v-if="error || serverError" class="error" role="alert">{{ error || serverError }}</p>
      <div class="modal-actions"><button type="button" :disabled="saving" @click="closeDialog">취소</button><button :disabled="saving" :aria-busy="saving">{{ saving ? '저장 중…' : '저장하기' }}</button></div>
    </form>
  </dialog>
</template>

<style scoped>
.word-dialog { position: fixed; inset: auto 24px 24px auto; z-index: 9; width: min(480px, calc(100% - 32px)); max-width: none; max-height: calc(100dvh - 48px); margin: 0; padding: 0; border: 1px solid var(--line); border-radius: 12px; color: var(--ink); background: var(--paper); box-shadow: 0 12px 40px #17201c26; overflow-y: auto; }
@media(max-width:520px) { .word-dialog { right: 16px; bottom: 16px; max-height: calc(100dvh - 32px); } }
.modal { width: 100%; margin: 0; box-shadow: none; }
.meaning-row + .meaning-row { margin-top: 12px; }
.meaning-controls { display: flex; align-items: center; gap: 8px; }
.meaning-controls input { min-width: 0; flex: 1; }
.meaning-controls .meaning-button { flex: none; display: grid; place-items: center; width: 44px; height: 44px; margin-top: 7px; padding: 0; border: 1px solid var(--green); border-radius: 6px; color: var(--green); background: var(--paper); font-size: 22px; line-height: 1; }
.meaning-controls .meaning-button:hover { color: var(--paper); background: var(--green); }
.word-dialog button:focus-visible,.word-dialog input:focus-visible,.word-dialog textarea:focus-visible { outline: 2px solid var(--green); outline-offset: 2px; }
@media (max-width: 600px) {
  .word-dialog { inset: auto 12px 12px; width: auto; max-height: calc(100dvh - 24px); }
  .modal { padding: 36px 20px 20px; }
}
</style>
