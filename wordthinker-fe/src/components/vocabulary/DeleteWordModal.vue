<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'

const props = defineProps({ word: { type: Object, required: true }, deleting: Boolean, error: String })
const emit = defineEmits(['close', 'confirm'])
const dialog = ref(null)
let returnFocus

onMounted(() => {
  returnFocus = document.activeElement
  dialog.value.showModal()
})
onBeforeUnmount(() => {
  dialog.value?.close()
  if (returnFocus?.isConnected) returnFocus.focus()
})

function close() {
  if (!props.deleting) emit('close')
}
</script>

<template>
  <dialog ref="dialog" class="delete-dialog" aria-labelledby="delete-word-title" aria-describedby="delete-word-description" :aria-busy="deleting" @cancel.prevent="close">
    <h2 id="delete-word-title">단어를 삭제할까요?</h2>
    <p id="delete-word-description"><strong>“{{ word.word }}”</strong> 단어가 단어장에서 삭제됩니다.</p>
    <p v-if="error" class="delete-error" role="alert">{{ error }}</p>
    <div class="delete-actions">
      <button type="button" autofocus :disabled="deleting" @click="close">취소</button>
      <button type="button" class="delete-confirm" :disabled="deleting" @click="!deleting && emit('confirm')">{{ deleting ? '삭제 중…' : '삭제하기' }}</button>
    </div>
  </dialog>
</template>

<style scoped>
.delete-dialog{width:min(400px,calc(100% - 32px));max-height:calc(100dvh - 32px);overflow-y:auto;padding:28px;border:1px solid var(--line);border-radius:12px;background:var(--paper);color:var(--ink);box-shadow:0 16px 48px #17201c33;animation:delete-dialog-enter 180ms ease}
.delete-dialog::backdrop{background:#17201c66}
.delete-dialog h2{margin:0 0 14px;font-size:20px;letter-spacing:-.5px}
.delete-dialog p{margin:0;font-size:14px;line-height:1.7;overflow-wrap:anywhere}
.delete-dialog .delete-error{margin-top:14px;color:#a54436}
.delete-actions{display:flex;justify-content:flex-end;gap:10px;margin-top:24px}
.delete-actions button{min-height:44px;padding:10px 18px;border:1px solid var(--line);border-radius:6px;background:var(--paper);font-size:13px;font-weight:600}
.delete-actions button:hover:not(:disabled){background:var(--mint);border-color:var(--green)}
.delete-actions .delete-confirm{background:#a54436;border-color:#a54436;color:white}
.delete-actions .delete-confirm:hover:not(:disabled){background:#87372c;border-color:#87372c}
.delete-actions button:disabled{opacity:.5;cursor:not-allowed}
.delete-actions button:focus-visible{outline:2px solid var(--orange);outline-offset:3px}
@keyframes delete-dialog-enter{from{opacity:0;transform:translateY(12px)}to{opacity:1;transform:translateY(0)}}
@media(prefers-reduced-motion:reduce){.delete-dialog{animation:none}}
</style>
