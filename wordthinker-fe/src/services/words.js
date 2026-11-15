import { apiFetch } from '@/services/api'

function wordDto(value) {
  return { ...(value.id !== undefined ? { id: value.id } : {}), word: value.word, meaning: value.meaning, example: value.example || '' }
}

export async function requestWords(action, value, signal) {
  const response = await apiFetch(`/api/words/${action}`, {
    method: action === 'select' ? 'GET' : action === 'insert' ? 'POST' : action === 'update' ? 'PUT' : 'DELETE',
    headers: value ? { 'Content-Type': 'application/json' } : {},
    body: value ? JSON.stringify(wordDto(value)) : undefined,
    cache: 'no-store', signal,
  })
  if (!response.ok) throw new Error('단어 요청에 실패했습니다. 로그인 상태와 서버 연결을 확인해 주세요.')
  if (action !== 'select') return
  const data = await response.json()
  if (!Array.isArray(data) || data.some(item => !item || !Number.isSafeInteger(item.id) || typeof item.word !== 'string' || typeof item.meaning !== 'string' || (item.example !== null && item.example !== undefined && typeof item.example !== 'string'))) {
    throw new Error('서버의 단어 목록 형식을 확인할 수 없습니다.')
  }
  return data.map(wordDto)
}
