# 현재 작업 체크포인트

## 2026-12-24 PR 준비
- 홈 카드 정렬과 번호 제거, 기존 백엔드 공백 변경 및 공개 전환 조사 기록을 develop 대상 PR에 포함한다.
- `npm run lint`, 임시 출력 경로 `npm run build`, 프론트·문서 `git diff --check` 통과. 전체 diff 검사는 기존 백엔드 공백 경고로 실패했다. Chrome 연결 부재로 화면 검증은 미실행했다.

## 2026-12-24 공개 전환 조사
- 로컬 추적 파일과 전체 로컬 Git 이력의 일부 자격 증명 패턴을 조사했다. 의존성 및 빌드 산출물이 추적되고, 커밋 작성자 이메일과 배포 구조가 공개될 수 있다. 비밀값 전문 스캔과 GitHub 원격 설정·운영 환경은 미확인이다.
- 기존 프론트 및 백엔드 작업을 보존했다. 공개 전 보안 설정, 이력 및 GitHub 설정 검토가 남아 있다.

## 2026-12-19 홈 카드 정렬
- 홈 카드 제목과 설명을 왼쪽 위로 배치하고 ‘지금 시작’은 오른쪽 위에 유지했다. `npm run lint`, 임시 출력 경로 `npm run build`, 변경 파일 `git diff --check` 통과. Chrome 연결 도구가 없어 수동 화면 검증은 미실행했다.

## 2026-12-19 홈과 단어장 숫자 제거
- 홈의 나만의 영단어장 카드와 단어장 페이지의 나의 단어장 제목 옆 `01`을 제거했다. 기존 백엔드 `JwtFilter.java` 변경을 보존했다.
- `npm run lint`와 임시 출력 경로 `npm run build` 통과. Chrome 연결 도구가 없어 화면 수동 검증은 미실행. 전체 `git diff --check`는 기존 백엔드 변경의 공백을 지적했다.

## 2026-12-16 단어 목록 로딩 표시
- 단어 조회 중 안내 문구 옆에 회전하는 원을 추가하고 동작 줄이기 설정에서는 회전을 멈춘다. 기존 목록 유지 동작을 보존했다.
- `npm run lint`, 임시 출력 경로 `npm run build` 통과. Chrome 연결 도구가 없어 화면 수동 검증은 미실행했다.

## 2026-12-16 정렬 변경 시 스크롤
- 회원 목록 재조회 중 기존 표를 유지해 로딩으로 페이지 높이가 급감하지 않도록 했다. 조회 중 표 조작은 막고 로딩 상태를 알린다.
- `npm run lint`, 임시 출력 경로 `npm run build` 통과. Chrome 연결 도구가 없어 실제 화면 검증은 미실행했다.
- 작업 전 변경된 `wordthinker-fe/index.html`, `wordthinker-fe/README.md`, 이 체크포인트를 보존했다.

## 2026-12-16 보안 점검
- 인증·배포 설정을 읽기 전용으로 검토했다. WebSecurity 전체 허용과 별도 JwtFilter, CSRF 비활성화, 개발용 CORS 출처의 운영 분리 여부를 백엔드에서 검토할 필요가 있다. 쿠키 발급·삭제 경로는 소스상 일치한다.
- 프론트에서 node scripts/check-auth.mjs, check-auth-expiry.mjs, check-oauth-callback.mjs 통과. 운영 환경 및 실제 서버는 미검증이다.

## 2026-12-16 canonical 주소
- 공통 HTML에 `https://longthink.cloud/` canonical을 설정했다. SPA의 모든 경로에 동일한 canonical이 적용된다. 실제 배포 및 검색엔진 반영은 별도 확인이 필요하다.
- 임시 출력 경로 프로덕션 빌드, 빌드 HTML의 canonical 및 `git diff --check` 확인을 통과했다.

## 2026-12-13 PR 준비
- `develop` 대상 PR에 현재 프론트 작업과 사용자 백엔드 변경을 원문 그대로 포함한다. `npm run lint`, 임시 출력 경로 프로덕션 빌드, `node scripts/check-vocabulary.mjs`, `node scripts/check-word-test.mjs`, 백엔드 `compileJava`, `git diff --check` 통과. Chrome 수동 검증과 실제 서버 연동은 미실행했다.

## 2026-12-13 영단어 테스트 표와 타이머
- 서버가 반환한 문제 전체를 뜻과 답안 입력란의 표로 표시한다. `requestAnimationFrame`과 `performance.now()`로 경과 시간을 표시하고 제출 시 중지한다. 빈 답은 오답이며 결과에 100점 환산 점수·시간·문답을 표시한다.
- `npm run lint`, 임시 출력 경로 빌드, `node scripts/check-word-test.mjs`, `git diff --check` 통과. Chrome 연결 도구가 없어 UI·타이머 수동 검증 및 실제 서버 연동은 미실행했다.

## 2026-12-13 페이지 전환 규칙
- 프론트엔드 `AGENTS.md` CSS 규칙에 공통 레이아웃의 페이지 페이드 아웃·인 전환과 동작 줄이기 대응을 유지하도록 추가했다.

## 2026-12-13 회원 영단어 테스트
- 기존 테스트를 회원 전용 뜻→영단어 입력 방식으로 교체하고 상단 메뉴에 연결했다. 10~100개를 지정해 `GET /api/words/wordtest?testRange=개수`로 조회하며 실제 반환 개수로 진행한다. 대소문자와 답의 앞뒤 공백을 무시해 채점한다.
- `npm run lint`, 임시 출력 경로 빌드, `node scripts/check-word-test.mjs`, `node scripts/check-vocabulary.mjs`, `git diff --check` 통과. Chrome 연결 도구가 없어 UI 수동 검증과 실제 인증 서버 연동은 미실행했다. 사용자 백엔드 변경은 조회만 했다.

## 2026-12-13 플래시카드 이전 단어
- 이전 단어 버튼을 추가하고 첫 단어에서는 마지막 단어로 순환한다. 이동 시 카드 앞면을 표시한다. Chrome 연결 도구가 없어 화면 수동 검증은 미실행했다.

## 2026-12-13 플래시카드 닫기 버튼
- 닫기 버튼을 창 오른쪽 위에 배치하고 제목·단어 개수 영역에 위쪽 여백을 추가해 겹침을 방지했다. Chrome 연결 도구가 없어 수동 화면 검증은 미실행했다.

## 2026-12-13 뜻 자동완성
- 뜻 입력란에 `autocomplete="off"`를 지정해 브라우저의 이전 입력값 자동완성을 끈다. 키보드 앱과 운영체제의 단어 추천은 별도 설정에 따른다.

## 2026-12-13 영단어 문자 검증
- 추가·수정 시 영문자를 필수로 하고 영문자와 띄어쓰기·하이픈·백틱·작은따옴표·물결표를 허용한다. 저장 시 검증하며 잘못된 입력을 보존하고 안내한다. Chrome 연결 도구가 없어 수동 화면 검증은 미실행했다.

## 2026-12-13 회원 단어 중복 응답
- 현재 불러온 목록의 기존 중복 검사는 유지하고 회원 추가·수정의 `400 duplicated word` 응답을 입력창의 중복 안내로 처리한다. 저장 실패 시 입력을 유지한다.
- `npm run lint`, 임시 출력 경로 빌드, `node scripts/check-vocabulary.mjs` 및 `git diff --check` 통과. Chrome 연결 도구와 실제 서버를 통한 수동 검증은 미실행했다. 사용자 백엔드 변경은 읽기만 했다.

## 2026-12-13 뜻 입력란 순서
- 새 뜻 입력란을 맨 아래에 추가하고 포커스한다. 맨 아래에는 +, 기존 입력란에는 − 버튼만 표시한다. lint, 임시 출력 경로 빌드, `git diff --check` 통과. Chrome 연결 도구가 없어 수동 화면 검증은 미실행했다.

## 2026-12-13 뜻 버튼 스타일
- 뜻 추가·삭제 버튼에 기존 녹색 테두리와 호버 스타일, 44px 조작 영역을 적용했다. `npm run lint`, 임시 출력 경로 빌드 및 `git diff --check` 통과. Chrome 연결 도구가 없어 화면 수동 검증은 미실행했다.

## 2026-12-13 CSS 지침
- `wordthinker-fe/AGENTS.md`에 현재 화면의 공통 색상·글꼴, 스타일 범위, 반응형 및 접근성 기준을 따르는 CSS 규칙을 추가했다.

## 2026-12-13 여러 뜻 입력
- `WordFormModal.vue`에서 뜻 입력란을 추가·삭제하고 빈 항목을 제외해 줄바꿈으로 저장한다. 수정 시 줄바꿈된 뜻을 분리한다. 기존 문자열 API 및 저장 형식을 유지한다.
- `npm run lint`, 임시 출력 경로 프로덕션 빌드, `node scripts/check-vocabulary.mjs`, `git diff --check` 검증. Chrome 연결 도구가 없어 화면 수동 검증은 하지 못했다.
- 아래 이전 작업 내용과 작업 시작 전 프론트·백엔드 변경을 보존한다.

- 갱신일: 2026-12-09
- 상태: 구현 및 자동 검증 완료

## 목표와 완료 조건
- 단어장 페이지 번호를 5개씩 표시하고 번호, 이전·다음 묶음, 첫·마지막 페이지 이동을 지원한다.
- 회원 목록을 Spring Data `VIA_DTO` 페이지 응답에 맞춘다.

## 제약과 보존할 변경
- 작업 전부터 변경된 백엔드 `AppConfig.java`는 사용자 변경이며 수정하지 않았다.
- 백엔드 파일은 읽기 전용. Chrome을 기본 브라우저로 사용한다.

## 진행과 결정
- 단어장 안내 문구 세 곳을 제거하고 목록 설정과 전체 가리기·단어 추가 버튼을 같은 도구 모음에 배치했다. 좁은 화면에서는 줄바꿈한다.
- 새 단어 추가·수정 공용 대화상자에서 안내 문구와 영단어·뜻·예문 placeholder를 제거하고 해당 설명 참조도 정리했다.
- `WordCollection.vue`에서 1~5, 6~10 등으로 번호를 묶고 이전 묶음은 마지막 번호, 다음 묶음은 첫 번호로 이동한다.
- `words.js`는 `content`와 `page.totalPages`, `page.totalElements`를 검증해 기존 내부 형식으로 변환한다. README 및 모의 검증을 갱신했다.

## 검증
- 도구 모음 변경: `npm run lint`, 임시 출력 경로 `npm run build`, `git diff --check` 통과. Chrome 연결 부재로 화면 수동 검증 미실행.
- 입력창 변경: `npm run lint`, 임시 출력 경로 `npm run build`, `git diff --check` 통과. Chrome 연결 부재로 화면 수동 검증 미실행.
- `npm run lint`, `npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-pagination-build`, `node scripts/check-vocabulary.mjs` 통과.
- Chrome 연결 플러그인이 없어 실제 화면 수동 검증은 미실행. 실제 서버 응답 및 인증 연동 미검증.

## 남은 작업과 다음 행동
- Chrome 연결 후 페이지 이동과 모바일 화면을 확인하고 실제 서버 응답을 검증한다.
- 기존 연동 의존성과 이전 기록은 [이전 체크포인트](archive/2026-12-09-before-pagination.md), [페이지네이션 인계](../vocabulary-pagination-handoff.md)를 참고한다.
