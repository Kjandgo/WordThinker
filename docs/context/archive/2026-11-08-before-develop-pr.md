# 현재 작업 체크포인트

## 후속 수정: 만료 코드 오타 지원 제거 (2026-11-08)
- 사용자 정정에 따라 ACCESS_TOKEN_EXPIRED만 자동 갱신 조건으로 유지. 코드·테스트·README 정리, 백엔드 변경 없음.
- node scripts/check-auth-expiry.mjs, npm run lint, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-expiry-code-build 통과. 실제 서버 연동 미검증.

## 현재 작업: 만료 응답 자동 갱신 (2026-11-08)
- src/services/api.js의 apiFetch 추가. Pinia 초기화 후 `/api/` 경로로 호출하며 메모리 토큰을 Bearer 헤더에 포함. Response 반환 계약 유지.
- 401 및 errorCode ACCESS_TOKEN_EXPIRED 시 쿠키로 POST /api/auth/refresh 후 원래 요청 한 번 재시도.
- 기존 auth.refresh의 동시 요청 공유 사용. 늦게 도착한 만료 응답은 이미 갱신된 토큰 사용. 본문·헤더·메서드 보존, 취소 확인, 반복 재시도 방지.
- 갱신 실패는 기존 스토어에서 세션 초기화 및 오류 기록, 최초 401 반환. 일반 401·403·JSON 아님은 갱신 없이 응답 보존.
- 현재 보호 API 소비처 없음(localStorage 단어장). 향후 보호 API는 apiFetch를 사용해야 함. n8n 및 refresh 자체는 기존 fetch 유지.
- scripts/check-auth-expiry.mjs에 자동 갱신·동시 요청·늦은 401·본문 재전송·실패·취소 검증 추가. README 계약 갱신.
- node scripts/check-auth-expiry.mjs, node scripts/check-auth.mjs, npm run lint, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-api-refresh-build 통과.
- 실제 서버 JWT·쿠키 연동 미검증. 백엔드 파일 수정 없음. 사용자 JwtUtil.java 추가 변경도 확인했으며 기존 변경 모두 보존.

## 후속 수정: 비모달 대화박스 (2026-11-08)
- 사용자 재요청에 따라 WordFormModal의 showModal을 show로 변경. 화면 오른쪽 아래 고정 대화박스로 표시하고 배경 차단·어두운 오버레이 제거.
- 대화박스가 열린 상태에서 단어장 조작 가능. 내부 Esc·취소·닫기 처리 및 닫을 때 원래 버튼 포커스 복귀. 수정 대상 변경 시 폼을 다시 생성하도록 key 추가.
- README 갱신. 백엔드 및 기존 사용자 변경 보존.
- npm run lint, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-nonmodal-dialog-build 통과. 실제 브라우저 대화박스/포커스/모바일 동작은 미검증(이전 iab 연결 불가).

## 후속 조정: 테이블 버튼 같은 줄 배치 (2026-11-08)
- WordCollection에 table-toolbar를 추가하여 전체 가리기 버튼은 왼쪽, 새 단어 추가 버튼은 같은 줄 오른쪽에 배치. 버튼 높이 38px 통일, 좁은 화면에서는 왼쪽 그룹 안에서 줄바꿈.
- npm run lint 및 npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-table-toolbar-build 통과. 실제 화면 검증 미실행(이전 iab 연결 불가). 백엔드와 기존 사용자 변경 보존.

## 후속 조정: 추가 버튼 위치 및 대화상자 (2026-11-08)
- 새 단어 추가 버튼을 VocabularyPage 상단에서 WordCollection 테이블 바로 위 오른쪽으로 이동. 빈 목록에서도 표시.
- WordFormModal 내부를 네이티브 dialog/showModal 기반 대화상자로 변경. 제목/설명 접근성 연결, autofocus, Esc·취소·닫기 처리, 해제 시 close 및 AI 요청 취소. 바깥 클릭으로 닫지 않음.
- 기존 추가·수정 폼, 중복 검증, 저장 이벤트, AI 제안 적용·타임아웃 로직 유지. README 갱신. 백엔드와 기존 사용자 변경 보존.
- npm run lint, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-word-dialog-build, node scripts/check-ai-workflow.mjs 통과.
- 실제 브라우저의 대화상자 포커스·Esc·저장·모바일 및 실제 AI 연동 검증 미실행(이전 iab 연결 불가).

## 후속 조정: 영단어 페이지 히어로 제거 (2026-11-08)
- VocabularyPage.vue에서 HeroSection 렌더링 및 import 제거. 큰 소개 영역 대신 작은 제목과 단어 추가·플래시카드 학습 버튼 배치.
- 학습 대상이 없을 때 비활성화, 모달·통계·테이블 연결 유지. README 갱신, 백엔드 및 기존 사용자 변경 보존.
- npm run lint 및 npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-no-hero-build 통과. 실제 브라우저 모달·모바일 화면 검증 미실행(이전 iab 연결 불가).

## 후속 조정: 가리기·관리 컨트롤 스타일 (2026-11-08)
- WordCollection.vue: 가리기 체크박스 라벨을 테두리·배경·선택 강조·hover·키보드 포커스가 있는 버튼 형태로 표시. 네이티브 체크박스 및 기존 상태 로직 유지.
- 수정은 녹색, 삭제는 붉은색 배경/테두리 및 hover·눌림 스타일 적용. 관리 열 너비에 맞춰 두 버튼을 세로로 중앙 배치.
- npm run lint 및 npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-table-controls-build 통과.
- 실제 브라우저 화면·상호작용 검증 미실행(이전 iab 연결 불가). 백엔드와 기존 사용자 변경 보존.

## 후속 조정: 단어장 테이블 중앙 정렬 (2026-11-08)
- WordCollection.vue의 헤더·셀을 수평/수직 중앙 정렬하고 가리기 체크박스 그룹 및 관리 버튼도 셀 중앙에 배치.
- 열 너비, 줄바꿈, 모바일 가로 스크롤 및 저장·학습 로직은 유지. 백엔드 수정 없음.
- npm run lint 및 npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-table-center-build 통과. 실제 브라우저 화면 검증 미실행(이전 iab 연결 불가).

## 후속 조정: 상단 메뉴 왼쪽 배치 (2026-11-08)
- AppHeader의 main-nav 자동 여백을 오른쪽으로 변경하여 메뉴를 로고 옆 왼쪽에 배치. 로그인·프로필은 오른쪽 유지, 모바일 다음 줄 배치 유지.
- npm run lint 및 npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-nav-left-build 통과. 브라우저 화면 검증 미실행(직전 작업에서 iab 연결 불가).

## 현재 작업: 대문 페이지와 상단 메뉴 (2026-11-08)
- `/`를 단어장 리다이렉트 대신 HomePage로 변경. 소개 문구, 영단어장 이동 버튼, 세 기능 진입 카드 제공.
- AppHeader에 영단어·셀프 영단어테스트·영단어게임 메뉴와 현재 경로 강조 추가. 로고는 홈 이동, 모바일 메뉴는 다음 줄로 배치.
- `/self-test`, `/word-game`은 ComingSoonPage를 공유하며 각 제목·개발 중 안내·단어장 및 홈 이동 제공.
- 기존 단어장, 데이터 저장, 로그인 프로필 및 미연결 로그아웃 동작 유지. 백엔드는 수정하지 않음.
- npm run lint 및 npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-home-build 통과.
- 개발 서버 기동 및 `/`, `/vocabulary`, `/self-test`, `/word-game`, 미등록 경로의 SPA 응답과 새 페이지 모듈 HTTP 200 확인. 이는 클라이언트 라우트 렌더링 검증과는 구분됨.
- iab 브라우저 연결 불가로 실제 메뉴 클릭·새로고침 렌더링·404 화면·키보드·모바일 수동 검증 미실행.
- README 라우트 안내 및 프론트 AGENTS.md 검증 기준 갱신. 이전 작업과 사용자 백엔드·푸터 변경, test/ 삭제 보존.

## 현재 작업: access token 만료 상황 테스트 (2026-11-08)
- scripts/check-auth-expiry.mjs 추가: 실제 Pinia 스토어 및 모의 fetch로 만료 토큰 상태, 명시적 갱신 성공, 중복 갱신 요청 공유, 갱신 401/403 시 상태 초기화·오류 안내·재시도 루프 없음을 검증.
- node scripts/check-auth-expiry.mjs, node scripts/check-auth.mjs, npm run lint 통과. 앱 코드는 변경하지 않음.
- 확인된 한계: isAuthenticated는 토큰 존재만 확인하여 만료 토큰도 로그인 상태로 표시. Authorization 헤더를 사용하는 보호 API 클라이언트 및 401 자동 갱신·원래 요청 재시도는 현재 미구현.
- 백엔드 JwtFilter는 만료 예외에 401 및 message: access token expired 반환하도록 작성됨(코드 조회만 수행).
- 실제 서버에 유효하게 서명된 만료 토큰을 전송하는 통합 검증은 미실행. 테스트의 서명 없는 만료 fixture는 로컬 상태 확인 전용이며 서버에 보내지 않음.
- 추가 사용자 백엔드 변경 JwtFilter.java, OAuthSuccessHandler.java도 확인했으며 기존 변경 모두 보존. 백엔드 수정 없음.

## 현재 작업: 원형 로그인 버튼과 프로필 메뉴 (2026-11-08)
- AppHeader.vue: 44px 원형 Google 로그인 링크, 프로필 버튼으로 계정 드롭다운 토글 구현.
- 바깥 클릭·Esc·포커스 이탈 시 닫힘, Esc는 프로필 버튼으로 포커스 복귀. 기존 프로필 이미지 대체 처리 유지.
- 로그아웃 경로는 사용자 추후 제공 예정. 항목은 비활성화하고 로그인 상태와 쿠키는 유지. 서버 요청 없음.
- README 갱신 및 ../logout-api-handoff.md에 미확정 계약과 후속 연결 작업 기록.
- npm run lint 및 npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-profile-menu-build 통과.
- npm run dev -- --host 127.0.0.1 기동 확인 후 종료. iab 브라우저 연결 불가로 클릭·키보드·모바일 화면 수동 검증 미실행.
- 기존 test/ 삭제, AuthController.java, AppFooter.vue 및 이전 작업 변경 보존. 백엔드 수정 없음.

## 최신 사용자 지시 (2026-11-08)
- 앞으로 PR 생성 시 사용자 백엔드 변경 사항도 함께 커밋·push하여 포함한다.
- 백엔드 파일 내용은 절대 수정하지 않는다. PR 포함 권한과 파일 수정 권한을 구분한다.
- 루트 및 프론트 AGENTS.md에 반영. 문서 변경만 수행했으며 백엔드 파일은 수정하지 않았다.
- 이 요청은 향후 PR 처리 규칙이며 현재 PR 생성 요청은 아님.

- 갱신일: 2026-11-07
- 상태: 프론트 구현 완료, 실제 OAuth 연동 검증 대기

## 목표와 제약
- 구글 OAuth 로그인 버튼, /oauth/callback, refresh 쿠키로 access token 발급 연결.
- 사용자 지시: wordthinker-be는 조회만 허용, 수정·추가·삭제 금지.
- 시작 전 백엔드 HealthCheck.java, WebSecurity.java, JwtFilter.java 변경이 있었으며 보존.

## 진행과 결정
- 프론트 src/services/auth.js, stores/auth.js, pages/OAuthCallbackPage.vue 추가.
- 헤더 로그인 링크 및 콜백 라우트, 새로고침 세션 복원 연결.
- POST /api/auth/refresh 응답 accessToken 및 memberInfo는 메모리에만 저장.
- credentials include, 15초 제한, 중복 호출 공유, 콜백 이탈 취소 및 오류 재시도.
- 기본 백엔드 http://localhost:8080, VITE_BACKEND_URL로 변경 가능.
- 기존 localStorage 단어 및 AI 흐름 유지. AGENTS.md 및 README 기록 추가.

## 검증
- npm run build, npm run lint 통과.
- node scripts/check-auth.mjs: 성공·쿠키 요청 옵션·401·응답 검증·취소 통과 (실제 서버 호출 없음).
- npm run dev 기동 확인. 브라우저 연결 iab 사용 불가로 화면·라우트·모바일 및 실제 OAuth 쿠키 연동 미검증.

## 남은 확인
- 백엔드 실행 후 구글 인증, front.domain, credential CORS 및 쿠키 설정 확인.
- 현재 백엔드 계약 POST /api/auth/refresh, 응답 { accessToken, memberInfo } 확인. 백엔드 변경 요구 없음.
- 개발 origin localhost:5173. 배포 시 /oauth/callback SPA fallback 필요.

## 참고
- 이전 체크포인트: archive/2026-11-07-previous-docker.md
- GC 절차: README.md


## 후속 작업: 로그인 프로필 사진
- 헤더에서 memberInfo.imgUrl을 원형 프로필 사진으로 표시. 누락·실패 시 name 첫 글자 대체, URL 변경 시 실패 상태 초기화.
- README 및 프론트 AGENTS.md 작업 기록 갱신. 백엔드 수정 없음. 시작 전 AuthServiceImpl.java 사용자 변경도 보존.
- npm run lint 통과. npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-profile-build 통과 (추적 dist 보존).
- 실제 로그인 및 이미지 렌더링 수동 검증 미실행: 이전 브라우저 연결 불가, 사용자 요청에 따라 서버 종료 상태 유지.


## 후속 작업: 단어장 테이블 및 개별 가리기
- WordCollection.vue: 학습 상태/영단어/뜻/예문/가리기/관리 테이블 및 행별 영단어·뜻 체크박스.
- 단어 ID별 메모리 상태로 필터 변경 중 유지, 새로고침 시 초기화. 가리기 시 예문 숨김. 기존 저장 형식 및 이벤트 계약 보존.
- 모바일 가로 스크롤, 테이블 헤더·체크박스 접근성 및 키보드 포커스 처리.
- npm run lint, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-table-build 통과.
- 브라우저 수동 검증 미실행(이전 iab 사용 불가). 개발 서버는 종료 상태 유지.
- README 및 AGENTS.md 갱신. 기존 로그인·프로필 작업과 백엔드 사용자 변경 보존.


## GitHub 대상 저장소
- 사용자 지정 PR 대상: https://github.com/Kjandgo/WordThinker.git (Kjandgo/WordThinker).
- origin fetch/push가 이미 해당 주소임을 확인. PR 요청 시 이 저장소를 사용하도록 프론트 AGENTS.md에 기록.
- 이번 요청으로 커밋·push·PR 생성은 하지 않음. 기존 변경 보존.


## 후속 작업: 테이블 크기 및 전체 가리기
- WordCollection: fixed 테이블 레이아웃과 열 너비, 학습 상태 버튼 88x36px로 상태 전환 시 열 재배치 방지.
- 현재 검색·필터 결과에 영단어/뜻 전체 가리기·보기 추가. 개별 체크박스와 같은 ID 배열을 사용하며 필터 밖 상태는 보존.
- npm run lint 및 npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-table-fixed-build 통과. 브라우저 수동 검증 미실행.
- AGENTS.md, README 갱신. 백엔드 변경 없음. 시작 시 git status는 깨끗했음.


## 후속 작업: 토큰 발급 경로 변경 (2026-11-08)
- 사용자 변경 계약에 맞춰 auth 서비스와 기존 check-auth 검증 경로를 POST /api/auth/refresh로 변경. README 및 프론트 지침 갱신.
- npm run lint, node scripts/check-auth.mjs, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-refresh-path-build 통과.
- 실제 서버 OAuth·쿠키 연동 미검증. 백엔드 쿠키 Path가 새 경로를 포함하는지 확인 필요.
- 시작 전 test/ 삭제, 백엔드 AuthController.java 및 프론트 AppFooter.vue 변경을 보존. 백엔드 수정 없음.

