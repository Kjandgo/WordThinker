import { apiFetch } from '@/services/api'

export async function requestTestWords(count, signal) {
  const response = await apiFetch(`/api/words/wordtest?${new URLSearchParams({ testRange: String(count) })}`, { method: 'GET', cache: 'no-store', signal })
  if (!response.ok) throw new Error('테스트 단어를 불러오지 못했습니다. 로그인 상태와 서버 연결을 확인해주세요.')
  const data = await response.json()
  if (!Array.isArray(data) || data.some(item => !item || typeof item.word !== 'string' || !item.word.trim() || typeof item.meaning !== 'string' || !item.meaning.trim())) throw new Error('서버의 테스트 단어 형식을 확인할 수 없습니다.')
  return data.map(({ word, meaning }) => ({ word, meaning }))
}
