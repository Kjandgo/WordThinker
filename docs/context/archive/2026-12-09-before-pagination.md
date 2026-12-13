# 현재 작업 체크포인트

## 2026-12-04 develop 대상 PR
- 사용자 요청으로 단어장 페이지네이션·검색, 로그인 실패 안내 및 사용자가 변경한 백엔드 파일과 스테이징된 삭제를 함께 포함한다. 백엔드 원문 보존.
- 프론트 lint, 임시 경로 빌드, 단어장·인증·만료·로그아웃·실패 화면 모의 검증 통과. 실서버·Chrome은 미검증이며 검색 쿼리 및 인증 예외 의존성은 아래 인계 문서 참조.

## 2026-12-04 OAuth 로그인 서버 오류
- `/oauth/callback?error=LOGIN_FAILED`에서 토큰 갱신 없이 기존 로그인 실패 화면을 재사용하고 서버 오류와 재로그인·비회원 이용을 안내한다. 사용자 백엔드 변경은 보존한다.
- lint, 임시 경로 빌드, 콜백·인증·갱신 이동 모의 검증 및 diff 검사 통과. 실제 OAuth 서버 및 Chrome 화면 검증은 미실행이다.

## 2026-12-04 refresh token 실패 안내
- `INVALID_REFRESH_TOKEN` 및 로그인 중·로그인 상태의 `REFRESH_TOKEN_NOT_EXISTS`는 `/auth/refresh-failed`로 이동한다. 일반 비회원의 쿠키 없음, 네트워크·서버 오류는 구분한다. 기존 백엔드와 이전 프론트 변경 보존.
- lint, 임시 경로 빌드, 인증·만료·이동·로그아웃 모의 검증 및 diff 검사 통과. 실제 OAuth·서버 인증 및 Chrome 화면 검증은 미실행. JWT 예외 처리와 Redis 장애 구분은 [인계](../refresh-token-failure-handoff.md) 참고.

## 2026-12-04 단어장 페이지네이션
- 회원 목록은 서버 페이지·정렬·검색 조건으로 조회하며 검색은 300ms 지연한다. 비회원은 로컬 검색, 회원 학습 필터·통계·플래시카드는 현재 페이지 기준이고 영단어테스트는 전체 페이지를 가져온다.
- lint, 임시 경로 빌드, 단어 API 모의 검증 통과. 기존 사용자 백엔드 변경은 보존. 백엔드 검색 쿼리 파라미터 불일치와 실서버·Chrome 미검증은 [인계](../vocabulary-pagination-handoff.md) 참고.

## 2026-12-02 ads.txt
- 요청한 Google 판매자 정보를 `wordthinker-fe/public/ads.txt`에 추가했다. 빌드 결과의 루트 파일과 내용 확인, 프로덕션 빌드 및 `git diff --check` 통과. 실제 배포 URL은 미확인이다.

## 2026-12-02 AdSense 스크립트
- 모든 Vue 라우트가 공유하는 `wordthinker-fe/index.html`의 head에 요청한 AdSense 스크립트를 추가했다.
- 임시 출력 경로 프로덕션 빌드 통과. 실제 배포 및 광고 로드는 확인하지 않았다.

## 2026-12-02 프론트 도메인 변경
- 프론트 Docker/Nginx 설정, 환경 예시, 검색엔진 안내와 README를 `https://longthink.cloud`로 변경했다. 기존 사용자 변경은 보존했다.
- 백엔드 CORS는 기존 도메인으로 고정되어 있으며 수정하지 않았다. 필요한 인증·운영 확인은 [도메인 변경 인계](../domain-migration-handoff.md)에 기록했다.
- 임시 출력 경로 `npm run build`, 사이트맵 XML 파싱 및 `git diff --check` 통과. DNS, 인증서, 배포 및 실제 OAuth/API 연동은 미검증이다.

## 2026-11-29 검색 결과 파비콘
- 구글 검색에서 지원하는 192×192 PNG 파비콘을 추가하고 홈 HTML에서 연결했다. 기존 SVG와 같은 녹색 W 디자인이다.
- 사용자 피드백에 따라 PNG의 W를 아래로 조정하여 기존 SVG의 글자 기준선에 맞췄다. 생성 이미지를 확인했다.
- 임시 출력 경로 프로덕션 빌드와 `git diff --check` 통과. 실제 배포 및 구글 재수집·검색 결과 표시는 미확인이다.

## 2026-11-28 ECS 배포 구성 기록
- 사용자에게 확인한 ECR 리포지토리·이미지 태그 및 ECS 클러스터별 태스크 정의를 `docs/frontend-harness.md`에 기록했다. 실제 AWS 리소스는 조회하지 않았다.

## 2026-11-28 검색엔진 안내
- 공개 도메인 기준 robots.txt와 sitemap.xml을 추가해 홈, 단어장, 영단어테스트 경로를 안내한다. OAuth 콜백과 준비 중 페이지는 사이트맵에서 제외했다.
- 프로덕션 빌드, 빌드 결과의 robots.txt 및 XML 파싱, `git diff --check` 통과. 실제 검색엔진 색인 여부는 배포 후 확인 필요.

## 2026-11-28 파비콘
- 브라우저 탭 파비콘을 헤더 로고와 비슷한 짙은 녹색의 비대칭 둥근 배경과 흰색 세리프 W로 변경했다. 이전 기본 ICO 파일은 삭제했다.
- 임시 출력 경로 프로덕션 빌드와 `git diff --check` 통과. Chrome 연결 도구 부재로 실제 탭 표시는 확인하지 않았다.

## 2026-11-27 PR 준비
- 사용자 요청: 프론트 영단어테스트와 HTTPS 배포 설정, 기존 백엔드 변경을 develop 대상 PR에 포함한다. 로컬 wordthinker-env.env는 제외하고 보존한다.
- npm run lint, 임시 출력 경로 npm run build, node scripts/check-auth.mjs 통과. Chrome 수동 점검 및 실제 OAuth·HTTPS 배포는 미검증이다.

## 2026-11-27 HTTPS Nginx 설정
- PR 준비: develop 대상. 프론트 테스트 화면·배포 설정과 사용자 백엔드 CORS·Secure 쿠키 변경을 함께 포함하고 로컬 환경 파일은 제외한다. 프론트 lint·도메인 지정 빌드·인증 모의 검증 통과. ECS 인증서 제공, Nginx 실행과 실제 OAuth는 미검증.
- OAuth localhost 수정: Docker 빌드 인자 VITE_BACKEND_URL 기본값 및 .env.example을 https://wordthinker.longthink.cloud로 지정했다. Dockerfile의 기존 프록시를 통해 백엔드 10.0.6.94:8080으로 연결한다. npm run lint, 도메인 지정 임시 경로 npm run build, node scripts/check-auth.mjs 통과. 실제 ECS 및 Google OAuth 연동은 미검증이며 이미지 재빌드·재배포가 필요하다.
- 백엔드 주소 확인 요청: 현재 사용자가 수정한 `wordthinker-fe/Dockerfile`의 Nginx 프록시가 이미 `http://10.0.6.94:8080`을 가리킨다. 별도 nginx.conf는 현재 존재하지 않는다. `.env.example`의 주소에는 스킴이 없으며 브라우저에서 사설 IP로 직접 접근하는 방식과 Nginx 프록시 방식의 차이를 확인해야 한다. 사용자 변경은 보존했다.
- ECS 배포 재검토: 사용자가 nginx.conf를 정적 파일 제공 및 사설 IP 백엔드 프록시로 수정한 상태를 보존했다. 현재 프론트 Dockerfile은 별도 내장 설정을 사용하므로 이 파일을 이미지에 복사하지 않는다. 실제 ALB/TLS 종료 위치와 백엔드 연결 방식이 확인되지 않아 설정 변경 없이 확인 결과를 전달한다.
- 요청: `wordthinker.longthink.cloud`의 443 연결을 위한 `wordthinker-fe/nginx.conf` 생성. 호스트 Nginx 전체 설정은 80번에서 HTTPS로 전환하고 443번에서 호스트 127.0.0.1:8080의 프론트 컨테이너로 프록시한다. 인증서는 Let's Encrypt 경로를 사용하며 최초 발급과 백엔드 HTTPS 주소 설정은 README 참고.
- 기존 백엔드·프론트·환경 파일 및 이 체크포인트의 사용자 변경을 보존. 실제 인증서 발급 및 서버 적용은 별도로 필요하다.
- `git diff --check` 통과. 로컬 Nginx 실행 파일이 없고 Docker 데몬 접근이 거부되어 `nginx -t` 및 실제 HTTPS 연결은 검증하지 못했다.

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

## 2026-11-18 Java 보안 점검
- 요청: 최근 Java 취약점과 프로젝트 영향 확인. 백엔드 수정 없음. 시작 시 미추적 루트 docker-compose.yml 보존.
- 로컬 java -version: Temurin 17.0.21+9. 운영 런타임 버전 미확인. Adoptium은 17.0.21.1을 최신 보안 릴리스로 안내하므로 업데이트 확인 필요.
- Gradle runtimeClasspath 오프라인 조회 성공: Spring Boot 4.1.1, Spring Security 7.1.1, Spring Data JPA 4.1.1. 확인한 Spring Security CVE-2026-47841/47877 및 Data JPA CVE-2026-47834의 수정 버전 이상.
- 전체 의존성 CVE 자동 스캔, 운영 환경 및 실제 악용 가능성 검증은 미실행. 기존 실서버 검증 대기 사항 유지.

## 2026-11-18 백엔드 Dockerfile
- 요청: 백엔드 Dockerfile 작성. 기존 미추적 `wordthinker-be/DockerFile`은 비어 있었고 루트 `docker-compose.yml`은 보존.
- Java 17 멀티 스테이지 Gradle bootJar 빌드와 비루트 런타임을 구성하고 백엔드 `.dockerignore`를 추가했다. 빌드 명령은 `docker build -f wordthinker-be/DockerFile wordthinker-be`.
- `docker build -f wordthinker-be/DockerFile -t wordthinker-be:local wordthinker-be` 이미지 빌드 성공. 컨테이너 실행 검증은 수행하지 않았다. DB·Redis·OAuth 등 런타임 설정 및 연동 검증은 별도로 필요하다.
- 후속 요청: 빌드 JDK를 Amazon Corretto 17로 변경하고 Gradle 실행에 필요한 findutils를 설치. Docker 이미지 빌드 성공, 런타임은 기존 Temurin JRE 유지.
- 후속 요청: 실행 단계도 amazoncorretto:17로 변경하고 숫자 UID/GID로 비루트 실행. 해당 이미지는 JDK를 포함하며 Docker 빌드 성공, 컨테이너 연동 미검증.
- DB CA 확인: 사용자 Dockerfile에 global-bundle.pem 복사 구문이 이미 존재. MariaDB JDBC의 serverSslCert 및 sslMode=verify-full 설정 필요. 실제 DB TLS 연결 미검증. Dockerfile과 인증서 사용자 변경 보존.

## 2026-11-22 프론트 Dockerfile
- 요청: 프론트 Dockerfile 재작성. 기존 무시 대상 wordthinker-fe/Dockerfile의 제거된 AI 프록시를 삭제하고 Node 22 빌드, Nginx 정적 제공 및 SPA fallback을 구성했다. VITE_BACKEND_URL은 빌드 인자로 지정하며 README에 사용법을 반영했다.
- npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-docker-build 및 docker build -t wordthinker-fe:local . 성공. 컨테이너 실행 및 실제 백엔드 연동은 검증하지 않았다.
- 작업 전 변경된 이 체크포인트와 미추적 .github/, 루트 docker-compose.yml, 백엔드 Docker 관련 파일 및 인증서는 보존했다. Dockerfile과 .dockerignore는 기존 Git ignore 대상이다.

## 2026-11-22 배포 가능 여부 확인
- 프론트/백엔드 Dockerfile과 인증 설정을 읽기 전용으로 검토. 프론트 이미지는 앞선 Docker 빌드 성공이나 실행 미검증; 백엔드는 이전 빌드 이후 현재 파일의 재빌드 및 실행 미검증.
- 운영 차단 사항: CORS origin이 localhost:5173으로 고정, refresh 쿠키 Secure=false, Redis 키 부재 시 로그아웃 NPE 가능. 운영 URL로 프론트 빌드, TLS, OAuth·DB·Redis 설정 및 실환경 검증 필요. 현재 JwtFilter 만료 응답은 유효한 단일 JSON으로 확인.
- 백엔드 Dockerfile 및 인증서 미추적, 프론트 Dockerfile ignore 대상. 기존 변경 보존.

## 2026-11-22 Docker 빌드 제외 정리
- 사용자 요청으로 프론트와 백엔드 .dockerignore를 정리했다. 의존성·빌드 산출물, 로컬 환경 파일·로그, 저장소·편집기 메타데이터만 제외하며 백엔드 CA 인증서와 소스·Gradle wrapper는 유지한다.
- 각 디렉터리에서 docker build -t wordthinker-fe:local . 및 docker build -t wordthinker-be:local . 성공(빌드 캐시 사용). 컨테이너 실행은 미검증. 프론트 .dockerignore는 Git ignore 대상, 백엔드 .dockerignore는 미추적.

## 2026-11-22 Git 제외 규칙 정리
- 프론트 .gitignore에서 Dockerfile과 .dockerignore 제외 규칙을 제거하고 README를 갱신했다. 로컬 Compose·환경 파일 제외는 유지한다. 백엔드 Dockerfile과 .dockerignore는 이미 추적 가능한 상태여서 백엔드 .gitignore는 변경하지 않았다.
- git status 및 git check-ignore로 Docker 파일 추적 가능과 로컬 환경 파일 제외를 확인했다. git diff --check 통과(CRLF 안내 경고만 출력).

## 2026-11-22 프론트 Compose 삭제
- 사용자 요청으로 추적 중이던 wordthinker-fe/docker-compose.yml만 삭제하고 관련 문서의 해당 파일 언급을 정리했다. 미추적 루트 docker-compose.yml은 보존했다. Git 상태로 삭제를 확인했다.

## 2026-11-22 프론트 환경변수 확인
- 프론트 소스에서 사용하는 사용자 설정은 공개 백엔드 주소 VITE_BACKEND_URL뿐이며 Vite 내장 BASE_URL도 사용한다. 프론트 디렉터리에 .env.example 외 환경 파일은 확인되지 않았다. VITE_* 값은 빌드 결과에 공개된다.
- 확인 시 추가로 백엔드 .gitignore 변경 및 루트 wordthinker-env.env 미추적 파일이 존재했으며 내용을 변경하지 않았다.

## 2026-11-22 Bearer 접두사 확인
- 사용자 요청을 확인한 결과 기존 apiFetch와 로그아웃 요청이 access token을 Authorization: Bearer <token>으로 전송하며 갱신 후 재시도에도 적용한다. refresh 요청은 쿠키를 사용한다. 코드 변경 불필요.
- node scripts/check-auth-expiry.mjs 및 node scripts/check-logout.mjs 통과. 모의 응답 검증이며 실제 서버 검증은 미실행.

## 2026-11-22 웹 유입 개선
- 첫 화면에 단어 기록·가리기·플래시카드 사용 안내, 비회원 저장 설명, 공유 및 링크 복사 기능을 추가했다. index.html에 검색 설명과 공유 메타데이터를 추가하고 홈 제목과 README를 갱신했다. 실제 공개 도메인은 확인되지 않아 canonical·사이트맵은 설정하지 않았다.
- npm run lint, npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-discovery-build, git diff --check 통과. Chrome 연결 도구가 없어 실제 화면과 공유 기능은 미검증. 검색 색인 및 유입 효과는 배포 후 확인 필요. 사용자 백엔드 및 기존 변경 보존.

## 2026-11-22 통합 PR 준비
- 사용자 요청으로 프론트 변경, 사용자 백엔드 변경 및 Docker·배포 파일을 develop 대상 PR에 포함한다. 루트 wordthinker-env.env는 환경 설정 파일이므로 제외하고 보존한다. 루트 docker-compose.yml은 비어 있다.
- 사용자 .github/workflows/deploy.yml은 루트에서 gradlew와 Dockerfile을 참조하지만 실제 파일은 wordthinker-be에 있고 .aws/task-definition.json도 확인되지 않아 배포 실행 전 수정이 필요하다. 사용자 파일 내용은 보존한다.
- 원격 develop과 작업 시작 HEAD 일치 확인. 프론트 lint/빌드, 양쪽 Docker 이미지 빌드 및 인증 모의 검증은 앞선 작업에서 통과. 실제 브라우저·컨테이너 실행·배포 검증 미실행.

## 2026-11-26 영단어 테스트
- 후속 요청으로 홈과 헤더의 영단어테스트 버튼도 제거했다. 테스트 페이지와 직접 경로는 유지한다.
- 홈과 헤더에서 게임 버튼을 제거하고 테스트 이름을 영단어테스트로 변경했다. 기존 게임 직접 경로는 유지했다.
- 저장된 회원 또는 비회원 단어를 불러와 뜻 확인 후 직접 맞힘 여부를 표시하고 결과와 재시작을 제공한다. 단어 데이터는 변경하지 않는다.
- npm run lint 및 임시 출력 경로 npm run build 통과. Chrome 연결 도구가 없어 실제 브라우저 수동 검증은 미실행. 기존 백엔드 변경 및 환경 파일 보존.
- 기존 회원 API 실서버 및 인증 검증 대기 사항은 위 기록을 참고한다.
