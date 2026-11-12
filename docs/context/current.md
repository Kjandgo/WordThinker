# 현재 작업 체크포인트

- 갱신일: 2026-11-12
- 상태: 페이지 페이드 구현 완료, 브라우저 수동 확인 미실행
- 최신 요청: 모바일 반응형 지원 구현 완료, 실제 모바일 브라우저 검증 대기.
- 최신 요청: 사용자 백엔드 변경 원문을 포함해 develop 대상 PR 제출 준비.
- 추가 요청: 로그아웃 성공 시 헤더 프로필 → 구글 로그인 버튼 전환에도 180ms 페이드 적용 완료.

## 목표와 완료 조건
- 모든 페이지 전환에 페이드 인·아웃 적용.
- 후속 요청: 메뉴 이동 시 중앙 배치 어긋남 수정. main.css에서 html에 scrollbar-gutter: stable both-edges를 지정해 페이지 높이 및 전환 중 스크롤바 유무에 따른 수평 이동 방지. 미지원 환경은 overflow-y: scroll 사용.

## 제약과 보존할 변경
- 중앙 정렬 수정 시작 시 실제 기존 변경은 백엔드 MemberWords.java만 확인됨. 이전 프론트 작업은 이미 작업 트리에 반영되어 있었으며 백엔드는 수정하지 않음.
- 시작 전 변경: 루트 AGENTS.md, 프론트 AGENTS.md, docs/context/current.md 및 미추적 백엔드 words/ 디렉터리. 기존 변경 보존, 백엔드 수정 없음.
- PR 기본 대상 develop. 이번 요청에는 커밋·PR 생성 없음.
- 이전 작업 및 인증 연동 미완료 사항: [이전 체크포인트](archive/2026-11-12-before-page-fade.md).

## 진행과 결정
- 모바일: 600px 이하 단어장 세로 카드(동일 데이터·가리기 상태 유지), 상단 메뉴 3열, 전체 너비 추가 버튼, 터치 영역 확대, 입력 폰트 16px, 긴 플래시카드 줄바꿈 및 창 내부 스크롤 적용.
- 공통 반응형은 src/assets/responsive.css를 main.css 뒤에 로드. 통계 3개 항목에 맞게 데스크톱 3열·모바일 2열+진행률 전체 너비. 홈 그리드 최소 너비 및 긴 텍스트 처리 보완.
- 이번 작업 시작 전 docs/context/current.md, README.md, main.css와 백엔드 MemberWords.java 변경 보존. 백엔드 수정 없음.
- DefaultLayout.vue의 RouterView 슬롯과 Transition(out-in, appear)으로 모든 하위 페이지의 본문에 180ms opacity 전환 적용.
- 다중 루트 페이지를 지원하는 공통 래퍼와 route.path 키로 동일 컴포넌트인 self-test/word-game 사이에도 전환 적용.
- 헤더·푸터 유지, prefers-reduced-motion에서 전환 생략. README 설명 갱신.

## 검증
- PR 준비: 프론트 lint, check-logout/auth/auth-expiry 및 wordthinker-pr-responsive-build 임시 경로 빌드 통과.
- 백엔드 gradlew.bat compileJava --no-daemon 실패: MemberCommandServiceImpl.java:47에서 Member.setLastLoginAt(LocalDateTime) 심볼 없음. 백엔드 원문 보존.
- 백엔드 검토 시 AuthServiceImpl의 rotateRefreshToken 성공(true) 시 BadCredentialsException을 던지는 조건 확인. 수정하지 않고 PR에 확인 필요 사항으로 기록.
- git fetch origin develop 완료. 페이드 효과는 이미 develop에 포함되어 이번 PR diff는 반응형·정렬 및 사용자 백엔드 변경 중심.
- 반응형 변경 후 npm run lint 및 npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-responsive-build 통과. 실제 모바일 화면·터치·가상 키보드·CRUD 수동 검증은 내장 브라우저 연결 문제로 미실행.
- 중앙 정렬 수정 후 npm run lint 및 npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-alignment-build 통과. git diff --check 통과. 브라우저 연결 문제로 시각 확인은 미실행이며 스크롤바에 따른 수평 이동 원인에 대한 수정임.
- 로그아웃 효과 변경 후 npm run lint, node scripts/check-logout.mjs 및 임시 경로 wordthinker-logout-fade-build 프로덕션 빌드 통과. 브라우저 연결 불가로 화면 수동 확인 미실행.
- npm run lint 통과.
- npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-page-fade-build 통과.
- npm run dev -- --host 127.0.0.1 정상 실행(5173).
- 브라우저 연결 시 Browser is not available: iab. 실제 페이지 이동·첫 표시·빠른 연속 이동·동작 줄이기 시각 검증 미실행.
- 사용자에게 앱 접속 전 내장 브라우저 연결 단계 실패이며 정확한 원인은 오류 메시지만으로 확인할 수 없다고 안내.

## 남은 작업과 다음 행동
- 브라우저 연결 복구 후 페이지 이동과 전환 효과 수동 확인.
