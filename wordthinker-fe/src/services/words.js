import { apiFetch } from '@/services/api'

function wordDto(value) {
  return { ...(value.id !== undefined ? { id: value.id } : {}), word: value.word, meaning: value.meaning, example: value.example || '' }
}

export async function requestWords(action, value, signal) {
  if (action === 'select') {
    const { page = 0, size = 20, sort = 'id', direction = 'desc', keyword = '' } = value || {}
    const params = new URLSearchParams({ page: String(page), size: String(size), sort: `${sort},${direction}` })
    if (keyword.trim()) params.set('keyword', keyword.trim())
    const response = await apiFetch(`/api/words/select?${params}`, { method: 'GET', cache: 'no-store', signal })
    if (!response.ok) throw new Error('단어 요청에 실패했습니다. 로그인 상태와 서버 연결을 확인해 주세요.')
    const data = await response.json()
    if (!data || !Array.isArray(data.content) || !data.page || !Number.isSafeInteger(data.page.totalPages) || data.page.totalPages < 0 || !Number.isSafeInteger(data.page.totalElements) || data.page.totalElements < 0 || data.content.some(item => !item || !Number.isSafeInteger(item.id) || typeof item.word !== 'string' || typeof item.meaning !== 'string' || (item.example !== null && item.example !== undefined && typeof item.example !== 'string'))) throw new Error('서버의 단어 목록 형식을 확인할 수 없습니다.')
    return { content: data.content.map(wordDto), totalPages: data.page.totalPages, totalElements: data.page.totalElements }
  }
  const response = await apiFetch(`/api/words/${action}`, {
    method: action === 'insert' ? 'POST' : action === 'update' ? 'PUT' : 'DELETE',
    headers: value ? { 'Content-Type': 'application/json' } : {},
    body: value ? JSON.stringify(wordDto(value)) : undefined,
    cache: 'no-store', signal,
  })
  if (!response.ok) {
    if ((action === 'insert' || action === 'update') && response.status === 400 && (await response.text()).trim() === 'duplicated word') throw new Error('이미 저장된 단어입니다.')
    throw new Error('단어 요청에 실패했습니다. 로그인 상태와 서버 연결을 확인해 주세요.')
  }
}
