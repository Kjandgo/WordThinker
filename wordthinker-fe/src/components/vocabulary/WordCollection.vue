<script setup>
import { computed, ref } from 'vue'

const props = defineProps({ words: Array, total: Number, search: String, filter: String, page: Number, pageSize: Number, sort: String, direction: String, totalPages: Number, resultCount: Number, member: Boolean, loading: Boolean })
defineEmits(['update:search', 'update:filter', 'update:page', 'update:pageSize', 'update:sort', 'update:direction', 'add', 'edit', 'remove', 'toggle'])
const hiddenWords = ref([])
const hiddenMeanings = ref([])
const allWordsHidden = computed(() => props.words.length > 0 && props.words.every(word => hiddenWords.value.includes(word.id)))
const allMeaningsHidden = computed(() => props.words.length > 0 && props.words.every(word => hiddenMeanings.value.includes(word.id)))
const firstPageInGroup = computed(() => Math.floor((props.page - 1) / 5) * 5 + 1)
const pageNumbers = computed(() => Array.from({ length: Math.min(5, props.totalPages - firstPageInGroup.value + 1) }, (_, index) => firstPageInGroup.value + index))

function toggleAll(target) {
  const hidden = target === 'words' ? hiddenWords : hiddenMeanings
  const isHidden = target === 'words' ? allWordsHidden.value : allMeaningsHidden.value
  const visibleIds = new Set(props.words.map(word => word.id))
  hidden.value = isHidden
    ? hidden.value.filter(id => !visibleIds.has(id))
    : [...new Set([...hidden.value, ...visibleIds])]
}
const filters = [{ value: 'all', text: '전체' }, { value: 'learning', text: '학습 중' }, { value: 'learned', text: '외운 단어' }]
</script>

<template>
  <section class="collection">
    <header><div><i>01</i><h2>나의 단어장</h2></div><small>{{ resultCount }}개의 단어</small></header>
    <div class="toolbar">
      <label class="search"><span>⌕</span><input :value="search" type="search" placeholder="단어나 뜻을 검색해보세요" @input="$emit('update:search', $event.target.value)"></label>
      <nav><button v-for="item in filters" :key="item.value" :class="{ active: filter === item.value }" @click="$emit('update:filter', item.value)">{{ item.text }}</button></nav>
    </div>
    <div class="table-toolbar">
      <div class="list-options" role="group" aria-label="목록 표시 설정">
        <label>페이지당 <select :value="pageSize" @change="$emit('update:pageSize', Number($event.target.value))"><option v-for="size in [20, 30, 50, 70, 100]" :key="size" :value="size">{{ size }}개</option></select></label>
        <label>정렬 기준 <select :value="sort" @change="$emit('update:sort', $event.target.value)"><option value="id">등록순</option><option value="word">영어 사전순</option><option value="meaning">한글 사전순</option></select></label>
        <label>정렬 방향 <select :value="direction" @change="$emit('update:direction', $event.target.value)"><option value="desc">내림차순</option><option value="asc">오름차순</option></select></label>
      </div>
      <div class="table-actions">
        <div class="bulk-visibility" role="group" aria-label="현재 목록 전체 가리기">
          <button :disabled="!words.length" :aria-pressed="allWordsHidden" @click="toggleAll('words')">{{ allWordsHidden ? '영단어 전체 보기' : '영단어 전체 가리기' }}</button>
          <button :disabled="!words.length" :aria-pressed="allMeaningsHidden" @click="toggleAll('meanings')">{{ allMeaningsHidden ? '뜻 전체 보기' : '뜻 전체 가리기' }}</button>
        </div>
        <button class="add-word-button" type="button" @click="$emit('add')">＋ 새 단어 추가</button>
      </div>
    </div>
    <p v-if="loading" class="loading-status" role="status"><span class="loading-spinner" aria-hidden="true"></span>단어를 불러오는 중…</p>
    <div v-if="words.length" class="table-scroll" role="region" aria-label="단어장 테이블" :aria-busy="loading" :inert="loading" tabindex="0">
      <table class="word-table">
        <caption class="sr-only">나의 단어장: 학습 상태, 영단어, 뜻, 예문 및 가리기 설정</caption>
        <colgroup><col class="status-col"><col class="word-col"><col class="meaning-col"><col class="example-col"><col class="visibility-col"><col class="actions-col"></colgroup>
        <thead>
          <tr><th scope="col">학습 상태</th><th scope="col">영단어</th><th scope="col">뜻</th><th scope="col">예문</th><th scope="col">가리기</th><th scope="col">관리</th></tr>
        </thead>
        <tbody>
          <tr v-for="(word, index) in words" :key="word.id" :class="{ learned: word.learned }">
            <td data-label="학습 상태">
              <button class="learning-toggle" :aria-pressed="word.learned" :aria-label="`${index + 1}번째 단어 학습 완료`" @click="$emit('toggle', word)">
                {{ word.learned ? '✓ 외운 단어' : '학습 중' }}
              </button>
            </td>
            <th scope="row" class="word-cell" :class="{ concealed: hiddenWords.includes(word.id) }">{{ hiddenWords.includes(word.id) ? '영단어 숨김' : word.word }}</th>
            <td data-label="뜻" class="meaning-cell" :class="{ concealed: hiddenMeanings.includes(word.id) }">{{ hiddenMeanings.includes(word.id) ? '뜻 숨김' : word.meaning }}</td>
            <td data-label="예문" class="example-cell">
              <span v-if="hiddenWords.includes(word.id) || hiddenMeanings.includes(word.id)" class="concealed">예문 숨김</span>
              <span v-else>{{ word.example || '—' }}</span>
            </td>
            <td data-label="가리기">
              <div class="row-visibility">
                <label><input v-model="hiddenWords" type="checkbox" :value="word.id" :aria-label="`${index + 1}번째 영단어 가리기`"> 영단어 가리기</label>
                <label><input v-model="hiddenMeanings" type="checkbox" :value="word.id" :aria-label="`${index + 1}번째 뜻 가리기`"> 뜻 가리기</label>
              </div>
            </td>
            <td data-label="관리"><div class="row-actions"><button :aria-label="`${index + 1}번째 단어 수정`" @click="$emit('edit', word)">수정</button><button :aria-label="`${index + 1}번째 단어 삭제`" @click="$emit('remove', word)">삭제</button></div></td>
          </tr>
        </tbody>
      </table>
    </div>
    <nav v-if="resultCount" class="pagination" aria-label="단어 목록 페이지">
      <button type="button" :disabled="page <= 1" aria-label="첫 페이지" @click="$emit('update:page', 1)">«</button>
      <button type="button" :disabled="firstPageInGroup <= 1" aria-label="이전 페이지 묶음" @click="$emit('update:page', firstPageInGroup - 1)">‹</button>
      <button v-for="number in pageNumbers" :key="number" type="button" :class="{ active: page === number }" :aria-label="`${number}페이지`" :aria-current="page === number ? 'page' : undefined" @click="$emit('update:page', number)">{{ number }}</button>
      <button type="button" :disabled="firstPageInGroup + 5 > totalPages" aria-label="다음 페이지 묶음" @click="$emit('update:page', firstPageInGroup + 5)">›</button>
      <button type="button" :disabled="page >= totalPages" aria-label="마지막 페이지" @click="$emit('update:page', totalPages)">»</button>
    </nav>
    <div v-if="!loading && !words.length" class="empty">
      <div>Aa</div><h3>{{ total || search || filter !== 'all' ? '검색 결과가 없어요' : '첫 단어를 기록해보세요' }}</h3>
      <p>{{ total || search || filter !== 'all' ? '다른 검색어나 필터를 사용해보세요.' : '내가 직접 만든 단어장이 가장 오래 기억에 남아요.' }}</p>
      <button v-if="!total && !search && filter === 'all'" @click="$emit('add')">단어 추가하기 →</button>
    </div>
  </section>
</template>

<style scoped>
.loading-status{display:flex;align-items:center;gap:10px;color:var(--muted);font-size:14px}
.loading-spinner{width:20px;height:20px;flex-shrink:0;border:2px solid var(--line);border-top-color:var(--green);border-radius:50%;animation:loading-spin .8s linear infinite}
@keyframes loading-spin{to{transform:rotate(360deg)}}
@media(prefers-reduced-motion:reduce){.loading-spinner{animation:none}}
.list-options{display:flex;flex-wrap:wrap;gap:12px;color:var(--muted);font-size:12px}
.list-options label{display:flex;align-items:center;gap:6px}
.list-options select,.pagination button{min-height:40px;padding:8px 10px;border:1px solid var(--line);border-radius:6px;background:var(--paper);color:var(--green)}
.pagination{display:flex;flex-wrap:wrap;align-items:center;justify-content:center;gap:4px;margin-top:20px;color:var(--muted);font-size:13px}
.pagination button{min-width:40px}
.pagination button.active{background:var(--green);border-color:var(--green);color:white}
.pagination button:disabled{opacity:.5;cursor:not-allowed}
.list-options select:focus-visible,.pagination button:focus-visible{outline:2px solid var(--green);outline-offset:2px}
.table-toolbar{display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:12px;margin-bottom:12px}
.table-actions{display:flex;flex-wrap:wrap;align-items:center;gap:10px;margin-left:auto}
.add-word-button{flex-shrink:0;min-height:38px;padding:8px 18px;border:1px solid var(--green);border-radius:6px;background:var(--green);color:white;font-size:12px;font-weight:600;white-space:nowrap}
.add-word-button:hover{border-color:var(--ink);background:var(--ink)}
.add-word-button:focus-visible{outline:2px solid var(--orange);outline-offset:3px}
.table-scroll{container-type:inline-size;overflow-x:auto;border:1px solid var(--line);background:var(--paper)}
.word-table{--status-width:clamp(100px,11cqw,120px);--visibility-width:clamp(112px,13cqw,140px);--actions-width:clamp(76px,9cqw,100px);--content-width:calc(100% - var(--status-width) - var(--visibility-width) - var(--actions-width));width:100%;table-layout:fixed;border-collapse:collapse;text-align:center;font-size:13px}
.status-col{width:var(--status-width)}.word-col{width:calc(var(--content-width)*.3)}.meaning-col{width:calc(var(--content-width)*.36)}.visibility-col{width:var(--visibility-width)}.actions-col{width:var(--actions-width)}
.bulk-visibility{display:flex;flex-wrap:wrap;align-items:center;gap:10px;min-width:0}
.bulk-visibility button{min-width:140px;min-height:38px;padding:8px 12px;border:1px solid var(--green);border-radius:4px;background:transparent;color:var(--green);font-size:12px}
.bulk-visibility button[aria-pressed="true"]{background:var(--green);color:white}
.bulk-visibility button:disabled{opacity:.5;cursor:not-allowed}
.bulk-visibility button:focus-visible{outline:2px solid var(--green);outline-offset:3px}
@media(max-width:520px){.bulk-visibility button{min-width:0;padding:8px;font-size:11px}.add-word-button{padding:8px 10px;font-size:11px}}
.word-table th,.word-table td{padding:18px clamp(4px,calc(2.4cqw - 11px),16px);border-bottom:1px solid var(--line);text-align:center;vertical-align:middle}
.word-table thead{background:var(--mint);color:var(--green);font-size:12px}
.word-table thead th{white-space:nowrap}
.word-table tbody tr:last-child>*{border-bottom:0}
.word-table .learned{background:#f0f4ee}
.word-cell{font:clamp(19px,2.2cqw,24px) 'DM Serif Display',serif;overflow-wrap:anywhere}
.meaning-cell{white-space:pre-wrap;overflow-wrap:anywhere}
.example-cell{color:var(--muted);white-space:pre-wrap;overflow-wrap:anywhere}
.concealed{color:var(--muted);font:500 12px/1.8 'Noto Sans KR',sans-serif}
.learning-toggle{width:88px;height:36px;padding:0;border:1px solid var(--line);border-radius:4px;background:transparent;color:var(--green);font-size:11px;white-space:nowrap}
.learning-toggle[aria-pressed="true"]{background:var(--green);color:white}
.row-visibility{display:grid;justify-content:center;gap:8px;white-space:nowrap}
.row-visibility label{display:flex;align-items:center;justify-content:center;gap:6px;min-height:36px;padding:7px 6px;border:1px solid var(--line);border-radius:6px;background:var(--paper);color:var(--muted);font-size:11px;cursor:pointer;transition:background .15s,border-color .15s,color .15s}
.row-visibility label:hover{border-color:var(--green);color:var(--green);background:#f0f4ee}
.row-visibility label:has(input:checked){border-color:var(--green);background:var(--mint);color:var(--green);font-weight:600}
.row-visibility label:has(input:focus-visible){outline:2px solid var(--green);outline-offset:2px}
.row-visibility input{flex-shrink:0;width:16px;height:16px;margin:0;accent-color:var(--green)}
.row-actions{display:grid;justify-content:center;gap:8px}
.row-actions button{min-width:64px;min-height:36px;padding:7px 12px;border:1px solid #b6cbbb;border-radius:6px;background:var(--mint);color:var(--green);font-size:12px;font-weight:600;white-space:nowrap}
.row-actions button:hover{border-color:var(--green);background:var(--green);color:white}
.row-actions button:last-child{border-color:#e7c9c2;background:#fbefec;color:#a54436}
.row-actions button:last-child:hover{border-color:#a54436;background:#a54436;color:white}
.row-actions button:active{box-shadow:inset 0 2px 4px #17201c20}
.table-scroll:focus-visible,.word-table button:focus-visible,.word-table input:focus-visible{outline:2px solid var(--green);outline-offset:2px}
.sr-only{position:absolute;width:1px;height:1px;padding:0;margin:-1px;overflow:hidden;clip:rect(0,0,0,0);white-space:nowrap;border:0}

@media (max-width: 600px) {
  .table-actions { width: 100%; }
  .bulk-visibility { flex: 1; }
  .bulk-visibility button { flex: 1; min-height: 44px; }
  .add-word-button { min-height: 44px; }
  .table-scroll { border: 0; background: transparent; }
  .word-table { display: block; min-width: 0; }
  .word-table colgroup { display: none; }
  .word-table thead { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); }
  .word-table tbody { display: grid; gap: 16px; }
  .word-table tbody tr { display: flex; flex-direction: column; min-width: 0; padding: 16px; border: 1px solid var(--line); border-radius: 10px; background: var(--paper); }
  .word-table th, .word-table td { display: block; width: 100%; min-width: 0; max-width: none; padding: 12px 0; border: 0; text-align: left; }
  .word-table td::before { content: attr(data-label); display: block; margin-bottom: 8px; color: var(--muted); font: 500 12px 'Noto Sans KR', sans-serif; }
  .word-table .word-cell { order: -1; padding-top: 0; font-size: 30px; }
  .row-visibility, .row-actions { display: flex; flex-wrap: wrap; justify-content: flex-start; }
  .row-visibility label, .row-actions button { flex: 1; min-height: 44px; }
  .learning-toggle { height: 44px; }
}
</style>
