# 현재 작업 체크포인트

- 갱신일: 2026-11-07
- 상태: 프론트 구현 완료, 실제 OAuth 연동 검증 대기

## 목표와 제약
- 구글 OAuth 로그인 버튼, /oauth/callback, refresh 쿠키로 access token 발급 연결.
- 사용자 지시: wordthinker-be는 조회만 허용, 수정·추가·삭제 금지.
- 시작 전 백엔드 HealthCheck.java, WebSecurity.java, JwtFilter.java 변경이 있었으며 보존.

## 진행과 결정
- 프론트 src/services/auth.js, stores/auth.js, pages/OAuthCallbackPage.vue 추가.
- 헤더 로그인 링크 및 콜백 라우트, 새로고침 세션 복원 연결.
- POST /auth/refresh 응답 accessToken 및 memberInfo는 메모리에만 저장.
- credentials include, 15초 제한, 중복 호출 공유, 콜백 이탈 취소 및 오류 재시도.
- 기본 백엔드 http://localhost:8080, VITE_BACKEND_URL로 변경 가능.
- 기존 localStorage 단어 및 AI 흐름 유지. AGENTS.md 및 README 기록 추가.

## 검증
- npm run build, npm run lint 통과.
- node scripts/check-auth.mjs: 성공·쿠키 요청 옵션·401·응답 검증·취소 통과 (실제 서버 호출 없음).
- npm run dev 기동 확인. 브라우저 연결 iab 사용 불가로 화면·라우트·모바일 및 실제 OAuth 쿠키 연동 미검증.

## 남은 확인
- 백엔드 실행 후 구글 인증, front.domain, credential CORS 및 쿠키 설정 확인.
- 현재 백엔드 계약 POST /auth/refresh, 응답 { accessToken, memberInfo } 확인. 백엔드 변경 요구 없음.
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

