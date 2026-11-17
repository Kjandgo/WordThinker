# 현재 작업 체크포인트

- 갱신일: 2026-11-15
- 상태: 구현·정적 및 모의 검증 완료, develop 대상 PR #8 생성 완료, 실서버 검증 대기

## 목표와 완료 조건
- 최신 요청: 로그인·로그아웃 시 헤더·본문·단어 목록 전환 부드럽게 적용.
- 최신 요청: 브라우저 confirm 대신 단어 삭제 확인 모달 표시.
- 최신 요청: 새 단어 추가·수정 입력창이 부드럽게 열리고 닫히도록 전환 적용.
- 최신 요청: 버튼 hover 색상 변화가 부드럽게 이어지도록 공통 전환 적용.
- 최신 UI 요청: 오류로 비어 있는 목록의 ‘목록 다시 불러오기’ 버튼에 기존 초록색 테두리·둥근 모서리·여백, hover/focus/disabled 스타일 적용. 표시 조건과 재조회 동작 유지.
- 최신 요청: AI 뜻 찾기 버튼·제안 UI·API 클라이언트·Vite 프록시·전용 검증 스크립트 제거. 수동 입력·회원/비회원 저장 유지.
- 비회원은 기존 localStorage 유지, 회원은 localStorage 접근 없이 백엔드 단어장 사용.

## 제약과 보존할 변경
- 시작 전 다수의 백엔드 변경·신규 파일·MemberWords 이동, 프론트 WordCollection.vue/README.md, 이 체크포인트 및 기존 아카이브 변경 존재. 모두 보존. 백엔드 수정 없음.
- 사용자 요청으로 프론트 변경과 사용자 백엔드 변경을 함께 커밋·push하여 develop 대상 PR #8 생성. 백엔드 소스 원문 보존.

## 진행과 결정
- main.js는 인증 복원 시작 후 앱을 즉시 mount하고 authReady를 provide. DefaultLayout은 준비 전 확인 화면만 렌더링하여 비회원 저장소 접근 방지 유지. 준비 후 본문 표시.
- DefaultLayout은 라우트·인증 여부로 본문 전환(180ms opacity/translateY, out-in), 퇴장 본문 inert 적용. OAuth 콜백은 인증 변경만으로 재마운트하지 않아 중복 refresh 방지.
- 헤더 인증 영역 최소 크기 지정, 프로필은 기존 인증 세션 refresh 중 유지. VocabularyPage는 단어 조회 중 화면과 결과 목록을 fade 전환. 모든 효과에 동작 줄이기 대응. main.js의 중복 스타일 import 정리.
- DeleteWordModal.vue: native dialog.showModal로 배경 조작·포커스 이동 제한, 취소 기본 포커스·Esc 취소·단어명·오류 표시·삭제 중 중복 요청 및 닫기 방지. 180ms 진입 효과와 동작 줄이기 대응.
- VocabularyPage에서 삭제 대상 선택 후 확인 버튼으로만 removeWord 호출. 성공 시 모달 및 해당 단어 수정창 닫기, 실패 시 모달 유지. 인증 전환 시 삭제 대상 초기화. useVocabulary.removeWord에서 confirm 제거 및 성공 여부 반환.
- 기존 백엔드 변경에 JwtUtil.java 및 WordsQueryController.java 이름 변경 추가 확인, 원문 보존.
- VocabularyPage.vue의 WordFormModal을 Vue Transition(out-in)으로 감싸 opacity·translateY를 180ms 전환. 닫히는 중 inert/pointer-events로 조작 방지, 동작 줄이기 설정 시 효과 생략. WordFormModal은 즉시 dialog.close 호출을 제거해 퇴장 효과 후 DOM에서 제거되며, 기존 포커스 복귀 유지.
- assets/interactions.css에서 버튼·링크의 배경·글자·테두리·그림자·밝기 180ms 전환. 마우스 환경에서 활성 버튼 hover 밝기 변화, 동작 줄이기 설정 시 전환 생략. WordCollection 행 버튼의 별도 transition 제거해 공통 규칙 적용.
- VocabularyPage.vue의 reload-button 스타일 추가. 최소 높이 44px 및 max-width 100%로 모바일 조작·폭 고려.
- WordFormModal.vue에서 AI 상태·요청·제안·스타일 제거. services/wordMeaning.js 및 scripts/check-ai-workflow.mjs 삭제. Vite AI 프록시 제거, .env.example은 백엔드 주소 예시로 변경. README 사용법 갱신. n8n 워크플로우와 Docker 인프라 파일은 보존.
- useVocabulary.js: 인증 전환 시 목록 교체 및 요청 취소, 세대별 응답 격리. 비회원 데이터 자동 업로드 없음. 로그아웃 시 비회원 데이터 복원.
- services/words.js: GET /api/words/select, POST /api/words/insert, DELETE /api/words/delete. 사용자 변경에 맞춰 전체 단어 API에 /api 접두사 적용. apiFetch는 /api/ 경로만 허용하며 인증 갱신 유지.
- main.js: 초기 세션 확인 화면만 먼저 mount하고 복원 후 단어장 렌더링으로 회원이 비회원 저장소를 읽는 초기 경쟁 방지.
- 최신 WordDTO(id, word, meaning, example)에 맞춰 조회 ID 유지. PUT /api/words/update에 서버 ID와 수정 내용을 단일 DTO로 전송. 삭제도 서버 ID 포함. 추가 후 목록 재조회로 서버 ID 확보, 재조회 실패 시 중복 추가 대신 재조회 안내. 회원 학습 상태는 메모리만 사용.
- VocabularyPage/WordFormModal: 로딩·오류·재조회·저장 중 상태 및 성공 시 닫기.
- 이전 테이블 작업(보존):
- WordCollection.vue의 최소 너비 960px 제거.
- 컨테이너 너비에 따라 조작 열·좌우 여백·영단어 글자 크기를 clamp로 조절.
- 조작 열을 제외한 너비를 단어·뜻·예문에 비례 배분. 긴 텍스트 줄바꿈 유지.
- 600px 이하 세로 카드 및 학습 상태 버튼 고정 크기 유지. README 갱신.

## 검증
- 백엔드 .\gradlew.bat compileJava 통과(UP-TO-DATE). 백엔드 런타임·DB·Redis·OAuth 연동 테스트 미실행.
- PR 직전 프론트 lint·임시 경로 빌드 및 check-vocabulary/check-auth/check-auth-expiry/check-logout 모두 통과. origin/develop과 시작 HEAD 동일 확인.
- 인증 전환 변경: npm run lint, node scripts/check-vocabulary.mjs, node scripts/check-auth-expiry.mjs, node scripts/check-logout.mjs 통과. npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-auth-transition-build 통과. 실제 OAuth·화면 전환은 Chrome 연결 도구 부재로 미검증.
- 삭제 모달 변경: npm run lint, node scripts/check-vocabulary.mjs, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-delete-modal-build 통과. 모의 검증에서 브라우저 confirm 호출 금지 및 삭제 성공/실패 반환 확인. Chrome 연결 도구 부재로 모달·포커스·Esc 실제 화면 검증 미실행.
- 입력창 전환 변경: npm run lint, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-dialog-transition-build, git diff --check 통과. Chrome 연결 도구 부재로 열기·닫기 애니메이션 실제 화면 검증 미실행.
- 버튼 색상 전환 변경: npm run lint, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-button-transitions-build, git diff --check 통과. Chrome 연결 도구 부재로 hover 실제 화면 검증 미실행.
- 재조회 버튼 CSS 변경: npm run lint, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-reload-button-build 및 git diff --check 통과. Chrome 연결 도구 부재로 실제 화면 수동 검증 미실행.
- AI 기능 제거 후 npm run lint, node scripts/check-vocabulary.mjs 통과. npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-no-ai-build 통과. git diff --check 통과. src/scripts/Vite/환경 예시/README에서 AI 호출·UI·삭제 스크립트 참조 없음 확인. Chrome 연결 부재로 수동 화면 검증 미실행.
- 2026-11-15 npm run lint, node scripts/check-vocabulary.mjs, node scripts/check-auth-expiry.mjs 통과.
- npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-member-words-build 통과.
- 신규 모의 검증은 비회원 저장, 회원 저장소 격리, 추가 후 서버 ID 확보, 회원 수정 성공·실패, 단일 DTO와 ID 직렬화, 조회·삭제 ID 유지, 전체 API 경로, 삭제 실패, 로그아웃 복원 및 오래된 응답 배제 확인.
- 실제 서버·OAuth 및 브라우저 수동 검증 미실행. Chrome 연결 도구 없음.
- 아래는 이전 테이블 작업 검증:
- npm run lint 통과.
- npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-fluid-table-build 통과.
- npm run dev -- --host 127.0.0.1 정상 실행(5173).
- 내장 브라우저 연결 실패: Browser is not available: iab. 실제 화면 크기 변경 수동 검증 미실행.

## 남은 작업과 다음 행동
- [회원 단어장 API 인계](../member-vocabulary-api-handoff.md): 회원 학습 상태 영속화 계약 없음.
- 실제 서버에서 회원 조회·추가·수정·삭제 및 토큰 만료 갱신 검증 필요.
- 브라우저 복구 후 601px부터 데스크톱까지 연속 축소, 긴 텍스트 및 모바일 카드 전환 확인.
- 이전 인증 연동 및 화면 검증 미완료 사항은 이전 기록 참고.

## 참고
- PR: https://github.com/Kjandgo/WordThinker/pull/8
- 브랜치: feat/member-vocabulary-and-transitions-20261115. 구현 커밋: c0bd366. 사용자 신규 CustomRedisException.java도 포함. merge 미실행.
- [이전 체크포인트](archive/2026-11-13-before-fluid-table.md)

## 2026-11-17 최신 배포 재검토
- 요청: 현재 상태 배포 가능 여부 재확인. 사용자 변경 AuthController/AuthServiceImpl/JwtFilter 보존, 백엔드 수정 없음.
- 쿠키 Path는 로그인·갱신·삭제 모두 /api/auth로 일치하여 이전 불일치 해결. refresh 회전 조건도 !rotateRefreshToken으로 수정 확인.
- 현재 디스크의 JwtFilter.java:69-70은 여전히 JSON 두 객체 연속 출력. api.js의 JSON 파싱 실패로 만료 자동 갱신 불가. 다른 JWT 오류 분기도 동일 형태. 사용자가 수정했다고 했으나 현재 파일 기준 미해결로 안내.
- 추가 발견: AuthServiceImpl.java:93에서 Redis 키 부재 시 redisRefreshToken=null에 equals 호출하여 NPE, 로그아웃 쿠키 삭제까지 도달 못 할 수 있음. null 안전 비교 필요.
- 실제 실행: 프론트 lint, check-auth/auth-expiry/logout/vocabulary 모두 통과. 임시 경로 wordthinker-deploy-recheck-20261117 프로덕션 빌드 통과. 백엔드 .\gradlew.bat compileJava --no-daemon 성공(UP-TO-DATE). git diff --check 통과.
- 판단: 공개 운영 배포 보류. 위 인증 오류 보완 필요. 운영 도메인/CORS/HTTPS/Secure 설정은 사용자 계획대로 추후 준비, 실제 OAuth/CRUD/만료/로그아웃 검증은 사용자가 직접 진행 예정. 이번 실행은 실서버·브라우저·DB/Redis 검증을 포함하지 않음.
