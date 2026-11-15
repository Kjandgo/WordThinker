import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { requestWords } from '@/services/words'

const STORAGE_KEY = 'wordy-vocabulary-v1'

export function useVocabulary() {
  const auth = useAuthStore()
  const words = ref([])
  const search = ref('')
  const filter = ref('all')

  const loading = ref(false)
  const saving = ref(false)
  const error = ref('')
  const session = computed(() => auth.isAuthenticated ? JSON.stringify(auth.memberInfo ?? true) : '')
  let generation = 0
  let controller

  async function reload() {
    const current = ++generation
    controller?.abort()
    const operation = new AbortController()
    controller = operation
    words.value = []
    error.value = ''
    saving.value = false
    loading.value = true
    const timeout = setTimeout(() => operation.abort(), 15000)
    try {
      if (auth.isAuthenticated) {
        const data = await requestWords('select', null, operation.signal)
        if (current !== generation) return
        words.value = data.map(value => ({ ...value, learned: false }))
      } else {
        const saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]')
        words.value = Array.isArray(saved) ? saved : []
      }
    } catch (cause) {
      if (current === generation) error.value = cause.name === 'AbortError' ? '단어 조회 시간이 초과되었습니다. 다시 시도해 주세요.' : cause.message
    } finally {
      clearTimeout(timeout)
      if (current === generation) loading.value = false
    }
  }
  watch(session, reload, { immediate: true, flush: 'sync' })
  onBeforeUnmount(() => { generation++; controller?.abort() })

  function persistGuest() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(words.value))
    } catch {
      error.value = '브라우저에 단어를 저장하지 못했습니다. 저장 공간과 설정을 확인해 주세요.'
    }
  }

  async function mutate(action, value, apply) {
    if (loading.value || saving.value) return false
    const current = generation
    const operation = new AbortController()
    controller = operation
    saving.value = true
    error.value = ''
    const timeout = setTimeout(() => operation.abort(), 15000)
    try {
      let refreshedWords
      if (auth.isAuthenticated) {
        await requestWords(action, value, operation.signal)
        if (current !== generation) return false
        if (action === 'insert') {
          try {
            refreshedWords = await requestWords('select', null, operation.signal)
          } catch {
            throw new Error('단어는 저장되었지만 목록을 불러오지 못했습니다. 다시 추가하지 말고 목록을 다시 불러와 주세요.')
          }
        }
      }
      if (current !== generation) return false
      apply(refreshedWords)
      if (!auth.isAuthenticated) persistGuest()
      return true
    } catch (cause) {
      if (current === generation) error.value = cause.name === 'AbortError' ? '단어 요청 시간이 초과되었습니다. 목록을 다시 불러와 저장 여부를 확인해 주세요.' : cause.message
      return false
    } finally {
      clearTimeout(timeout)
      if (current === generation) saving.value = false
    }
  }

  const visibleWords = computed(() => {
    const query = search.value.trim().toLowerCase()
    return words.value.filter(word => {
      const matchesState = filter.value === 'all' || (filter.value === 'learned' ? word.learned : !word.learned)
      const matchesQuery = !query || `${word.word} ${word.meaning} ${word.example}`.toLowerCase().includes(query)
      return matchesState && matchesQuery
    })
  })
  const learnedCount = computed(() => words.value.filter(word => word.learned).length)
  const progress = computed(() => words.value.length ? Math.round(learnedCount.value / words.value.length * 100) : 0)

  async function saveWord(value, editingId) {
    const isEditing = editingId !== undefined && editingId !== null
    const existing = isEditing ? words.value.find(word => word.id === editingId) : null
    if (isEditing && !existing) return false
    const payload = existing ? { ...value, id: existing.id } : value
    return mutate(existing ? 'update' : 'insert', payload, refreshedWords => {
      if (existing) Object.assign(existing, value)
      else if (refreshedWords) words.value = refreshedWords.map(item => ({ ...item, learned: words.value.find(word => word.id === item.id)?.learned ?? false }))
      else words.value.unshift({ id: crypto.randomUUID(), ...value, learned: false, createdAt: new Date().toISOString() })
    })
  }
  async function removeWord(word) {
    if (loading.value || saving.value || !words.value.some(item => item.id === word.id)) return false
    return mutate('delete', word, () => { words.value = words.value.filter(item => item.id !== word.id) })
  }
  function toggleLearned(word) {
    if (loading.value || saving.value) return
    word.learned = !word.learned
    if (!auth.isAuthenticated) persistGuest()
  }

  return { words, search, filter, visibleWords, learnedCount, progress, saveWord, removeWord, toggleLearned, loading, saving, error, reload, session }
}
