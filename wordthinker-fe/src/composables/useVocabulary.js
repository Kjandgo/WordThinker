import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { requestWords } from '@/services/words'

const STORAGE_KEY = 'wordy-vocabulary-v1'

export function useVocabulary({ allPages = false } = {}) {
  const auth = useAuthStore()
  const words = ref([])
  const search = ref('')
  const filter = ref('all')
  const page = ref(1)
  const pageSize = ref(20)
  const sort = ref('id')
  const direction = ref('desc')
  const appliedSearch = ref('')
  const resultCount = ref(0)
  const serverPages = ref(0)
  const member = computed(() => auth.isAuthenticated)

  const loading = ref(false)
  const saving = ref(false)
  const error = ref('')
  const session = computed(() => auth.isAuthenticated ? JSON.stringify(auth.memberInfo ?? true) : '')
  let generation = 0
  let controller
  let searchTimer
  const learnedIds = new Set()

  async function reload() {
    const current = ++generation
    controller?.abort()
    const operation = new AbortController()
    controller = operation
    error.value = ''
    loading.value = true
    const timeout = setTimeout(() => operation.abort(), 15000)
    try {
      if (auth.isAuthenticated) {
        const options = { page: allPages ? 0 : page.value - 1, size: allPages ? 100 : pageSize.value, sort: sort.value, direction: direction.value, keyword: appliedSearch.value }
        let data = await requestWords('select', options, operation.signal)
        if (allPages) {
          const content = [...data.content]
          for (let index = 1; index < data.totalPages; index++) {
            const next = await requestWords('select', { ...options, page: index }, operation.signal)
            content.push(...next.content)
          }
          data = { ...data, content }
        }
        if (current !== generation) return
        if (!allPages && data.totalPages > 0 && page.value > data.totalPages) {
          page.value = data.totalPages
          return
        }
        words.value = data.content.map(value => ({ ...value, learned: learnedIds.has(value.id) }))
        resultCount.value = data.totalElements
        serverPages.value = data.totalPages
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
  watch(session, () => {
    clearTimeout(searchTimer)
    learnedIds.clear()
    words.value = []
    resultCount.value = 0
    page.value = 1
    appliedSearch.value = search.value.trim()
    reload()
  }, { immediate: true, flush: 'sync' })
  watch(search, value => {
    clearTimeout(searchTimer)
    if (member.value) { generation++; controller?.abort(); loading.value = false }
    searchTimer = setTimeout(() => {
      appliedSearch.value = value.trim()
      if (page.value !== 1) page.value = 1
      else if (member.value) reload()
    }, 300)
  })
  watch([pageSize, sort, direction], () => {
    if (page.value !== 1) page.value = 1
    else if (member.value) reload()
  }, { flush: 'sync' })
  watch(page, () => { if (member.value && !allPages) reload() }, { flush: 'sync' })
  onBeforeUnmount(() => { generation++; clearTimeout(searchTimer); controller?.abort() })

  function persistGuest() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(words.value))
    } catch {
      error.value = '브라우저에 단어를 저장하지 못했습니다. 저장 공간과 설정을 확인해 주세요.'
    }
  }

  async function mutate(action, value, apply) {
    if (loading.value || saving.value) return false
    const currentSession = session.value
    const operation = new AbortController()
    saving.value = true
    error.value = ''
    const timeout = setTimeout(() => operation.abort(), 15000)
    try {
      if (auth.isAuthenticated) {
        await requestWords(action, value, operation.signal)
        if (currentSession !== session.value) return false
        await reload()
        if (currentSession !== session.value) return false
        if (error.value) error.value = '단어 변경은 저장되었지만 목록을 불러오지 못했습니다. 목록을 다시 불러와 주세요.'
      } else {
        apply()
        persistGuest()
      }
      return true
    } catch (cause) {
      if (currentSession === session.value) error.value = cause.name === 'AbortError' ? '단어 요청 시간이 초과되었습니다. 목록을 다시 불러와 저장 여부를 확인해 주세요.' : cause.message
      return false
    } finally {
      clearTimeout(timeout)
      saving.value = false
    }
  }

  const visibleWords = computed(() => {
    const query = appliedSearch.value.toLowerCase()
    return words.value.filter(word => {
      const matchesState = filter.value === 'all' || (filter.value === 'learned' ? word.learned : !word.learned)
      const matchesQuery = member.value || !query || `${word.word} ${word.meaning}`.toLowerCase().includes(query)
      return matchesState && matchesQuery
    })
  })
  const sortedWords = computed(() => [...visibleWords.value].sort((a, b) => {
    const result = sort.value === 'id'
      ? (typeof a.id === 'number' && typeof b.id === 'number' ? a.id - b.id : (a.createdAt || '').localeCompare(b.createdAt || ''))
      : String(a[sort.value] || '').localeCompare(String(b[sort.value] || ''), sort.value === 'meaning' ? 'ko' : 'en', { sensitivity: 'base' })
    return direction.value === 'asc' ? result : -result
  }))
  const totalPages = computed(() => member.value ? Math.max(1, serverPages.value) : Math.max(1, Math.ceil(sortedWords.value.length / pageSize.value)))
  const pageWords = computed(() => member.value ? visibleWords.value : sortedWords.value.slice((page.value - 1) * pageSize.value, page.value * pageSize.value))
  watch(filter, () => { if (!member.value) page.value = 1 })
  watch(totalPages, value => { if (!member.value && page.value > value) page.value = value }, { flush: 'sync' })
  const learnedCount = computed(() => words.value.filter(word => word.learned).length)
  const progress = computed(() => words.value.length ? Math.round(learnedCount.value / words.value.length * 100) : 0)

  async function saveWord(value, editingId) {
    const isEditing = editingId !== undefined && editingId !== null
    const existing = isEditing ? words.value.find(word => word.id === editingId) : null
    if (isEditing && !existing) return false
    const payload = existing ? { ...value, id: existing.id } : value
    return mutate(existing ? 'update' : 'insert', payload, () => {
      if (existing) Object.assign(existing, value)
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
    if (member.value) word.learned ? learnedIds.add(word.id) : learnedIds.delete(word.id)
    if (!auth.isAuthenticated) persistGuest()
  }

  return { words, search, filter, visibleWords, page, pageSize, sort, direction, totalPages, pageWords, resultCount, member, learnedCount, progress, saveWord, removeWord, toggleLearned, loading, saving, error, reload, session }
}
