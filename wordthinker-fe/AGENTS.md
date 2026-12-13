# wordthinker-fe/AGENTS.md

## 작업 기록 (2026-11-07)

- 학습 상태 전환 시 열 너비가 변하지 않도록 테이블 fixed 레이아웃·열 너비 및 학습 버튼 88×36px을 지정했다. 현재 검색·필터 결과의 영단어/뜻 전체 가리기·보기 버튼을 추가하고 개별 체크박스 상태와 연동한다.

- WordCollection을 학습 상태·영단어·뜻·예문·가리기·관리 열의 테이블로 변경했다. 행별 영단어/뜻 가리기는 ID별 화면 상태로 유지하며 저장 데이터는 변경하지 않는다. 가리기 시 예문도 숨기고 모바일은 가로 스크롤을 사용한다. lint 및 임시 출력 경로 프로덕션 빌드 통과, 브라우저 수동 검증 미실행.

- 로그인 후 헤더는 `memberInfo.imgUrl`의 프로필 사진을 원형으로 표시한다. 이미지 누락·로드 실패 시 사용자 이름 첫 글자를 표시하고 이미지 변경 시 재시도한다. 백엔드는 조회만 했다.

- 헤더 안내 버튼을 구글 로그인 링크로 교체했다. 기본 백엔드는 `http://localhost:8080`이며 `VITE_BACKEND_URL`로 변경한다.
- `/oauth/callback`에서 `POST /api/auth/refresh`를 credentials 포함으로 호출하고 `{ accessToken, memberInfo }`를 Pinia 메모리에만 저장한다. 새로고침 시 세션 복원, 중복 요청 공유, 15초 제한 및 콜백 이탈 시 취소를 처리한다.
- refresh 쿠키는 백엔드의 HttpOnly 및 Path 설정을 사용하며 프론트 저장소에 토큰을 영구 저장하지 않는다. 기존 단어 localStorage 및 AI 연동은 유지한다.
- 사용자 요청으로 백엔드 파일은 조회만 했다. 기존 백엔드 변경을 보존한다. 실제 OAuth 인증 및 쿠키 연동은 실행 환경에서 별도 확인한다.

## 담당 범위

- 이 폴더의 코딩 에이전트는 프론트엔드 구현과 검증을 담당한다. 저장소 루트의 `AGENTS.md`에 정의된 담당 범위와 작업 흐름을 함께 따른다.
- 백엔드 및 n8n·Docker 변경이 필요한 경우 루트의 범위 규칙을 먼저 확인하고, 프론트엔드 연동 요구사항은 `../docs/frontend-harness.md`의 양식으로 인계한다.
- 세션 시작 시 `../docs/context/README.md`와 `../docs/context/current.md`를 확인한다. 작업 종료·전환 시 해당 GC 절차로 체크포인트를 갱신한다.

## 프로젝트 개요

- WordThinker는 영단어와 한국어 뜻, 영어 예문을 관리하는 개인 단어장이다.
- Vue 3, Vite, Vue Router, Pinia를 사용하는 JavaScript ES Modules 프로젝트다.
- 단어 추가·수정·삭제, 검색·필터, 학습 상태 관리, 학습 모달을 제공한다.
- 비회원 단어는 기존 localStorage에, 회원 단어는 백엔드에 저장한다. 단어·뜻·예문은 수동 입력하며 AI 뜻 조회 기능은 제거했다.
- Node.js 버전은 `package.json`의 `engines` 조건을 따른다. 의존성 설치와 실행은 npm을 사용한다.

## 디렉토리 구조

```text
src/
  main.js                 # 앱 초기화 및 플러그인 등록
  App.vue                 # 최상위 라우트 렌더링
  router/                 # 라우트 정의, 히스토리, 페이지 제목
  layouts/                # 공통 페이지 레이아웃
  pages/                  # 라우트별 화면
  components/layout/      # 공통 헤더와 푸터
  components/vocabulary/  # 단어장 UI와 모달
  components/icons/       # 아이콘 컴포넌트
  composables/            # 재사용 상태와 단어 관리 로직
  services/               # 외부 API 호출
  stores/                 # Pinia 스토어
  assets/                 # 스타일과 이미지
public/                   # 그대로 제공하는 정적 파일
n8n/                      # AI 뜻 조회 워크플로우
scripts/                  # 검증 스크립트
vite.config.js            # Vite, 경로 별칭, 개발·preview 프록시
```

## 코드 규칙

- 기존 파일의 스타일을 따른다. JavaScript는 2칸 들여쓰기, 작은따옴표, 세미콜론 생략을 기본으로 한다.
- Vue 컴포넌트는 Composition API와 `<script setup>`을 사용한다.
- 컴포넌트와 페이지 파일명은 PascalCase, 함수와 변수는 camelCase, composable은 `use` 접두사를 사용한다.
- `src` 내부 모듈 참조에는 기존 `@/` 경로 별칭을 활용한다.
- 페이지는 화면을 조합하고, 재사용 UI는 `components`, 상태·도메인 로직은 `composables` 또는 `stores`, API 호출은 `services`에 둔다.
- 컴포넌트 간 데이터 전달은 props와 emits를 사용하고, props를 직접 변경하지 않는다.
- 새 페이지는 `src/pages/`에 만들고 `src/router/routes.js`의 공통 레이아웃 하위에 등록한다. 페이지 지연 로딩과 `meta.title`을 유지한다.
- 사용자 안내와 오류 메시지는 기존 한국어 UI와 어조를 맞춘다.
- 비동기 요청은 오류, 로딩 상태, 취소를 처리한다. AI 조회 시 단어 변경·모달 닫기에 따른 취소와 기존 입력에 대한 제안 적용 흐름을 유지한다.
- API 계약이나 실행 설정을 바꾸면 관련 프론트 코드, n8n 워크플로우, README를 함께 확인한다.

## CSS 및 화면 디자인

- CSS를 작성하거나 변경하기 전에 현재 페이지와 관련 컴포넌트의 스타일을 확인하고, 기존 색상·글꼴·간격·테두리·버튼 형태와 일관되게 적용한다.
- `src/assets/main.css`의 공통 색상 변수(`--ink`, `--muted`, `--green`, `--cream`, `--paper`, `--line`, `--orange`, `--mint`)와 기존 공통 스타일을 우선 활용한다. 본문은 Noto Sans KR, 영문 제목과 강조에는 기존 DM Serif Display 사용 방식을 따른다.
- 컴포넌트에 한정되는 스타일은 해당 Vue 컴포넌트의 scoped 스타일에 두고, 여러 화면에 적용되는 스타일은 기존 공통 CSS 구조를 따른다. 전역 선택자를 변경할 때는 다른 화면에 미치는 영향을 확인한다.
- 페이지 전환에는 페이드 아웃·페이드 인을 적용한다. 공통 레이아웃의 `src/layouts/DefaultLayout.vue`에 있는 `page-fade` 전환을 재사용하고, 이전 페이지가 사라진 뒤 새 페이지가 나타나는 기존 180ms 효과와 `prefers-reduced-motion` 대응을 유지한다.
- `src/assets/responsive.css`와 관련 컴포넌트의 기존 반응형 기준을 확인하고 데스크톱과 모바일에서 내용이 잘리거나 조작이 어려워지지 않도록 한다. 모바일 입력 필드는 기존 16px 글자 크기를 유지한다.
- 버튼과 입력 요소의 키보드 포커스, 비활성화 상태 및 충분한 가독성을 유지한다. 움직임을 추가할 때는 기존 `prefers-reduced-motion` 대응을 따른다.

## 절대 금지

- API 키, 토큰, 비밀번호 등 비밀값을 소스, 커밋, 로그에 넣지 않는다. OpenAI API 키를 프론트 코드나 `VITE_*` 환경변수에 넣지 않는다.
- 마이그레이션 없이 localStorage 키 `wordy-vocabulary-v1`이나 저장 데이터 형식을 변경하여 기존 단어 데이터를 잃게 하지 않는다.
- 사용자의 요청과 무관한 파일 변경, 기존 작업 덮어쓰기, 데이터 삭제, Git 이력 초기화를 하지 않는다.
- `node_modules/`, `dist/`, 로컬 환경 설정 파일을 커밋하지 않는다. `package-lock.json`은 의존성 변경 시 함께 갱신한다.
- AI 조회의 입력 검증, 호출 제한, 오류 처리, 타임아웃을 임의로 제거하지 않는다.
- 실제 외부 AI 호출이나 n8n 운영 워크플로우 변경을 자동 검증 과정에 포함하지 않는다. 별도로 요청된 경우에만 수행한다.

## PR 규칙

- PR의 기본 대상(base) 브랜치는 `develop`이다. 사용자가 다른 대상을 명시한 경우에만 변경한다.

- GitHub 대상 저장소는 `https://github.com/Kjandgo/WordThinker.git` (`Kjandgo/WordThinker`)이며 `origin`의 fetch/push 주소로 설정되어 있다.
- 사용자가 PR 생성을 요청하면 이 저장소로 브랜치를 push하고 PR을 생성한다. 프론트 요청의 변경 사항과 사용자가 만든 백엔드 변경 사항을 함께 커밋·push하여 포함한다. 백엔드 파일 내용은 절대 수정하지 않으며 기존 변경을 원문 그대로 보존한다.
- PR은 하나의 목적에 집중하고, 무관한 리팩터링이나 전체 파일 포맷 변경을 포함하지 않는다.
- 제목과 본문에 해결하려는 문제, 변경 후 동작, 수행한 검증을 명확하게 적는다.
- UI 변경은 가능하면 스크린샷을 첨부하고, API·저장 형식·환경 설정 변경은 호환성과 필요한 적용 절차를 설명한다.
- 새 의존성은 필요한 이유를 설명하고 `package.json`과 `package-lock.json`을 함께 반영한다.
- 실행하지 못한 검증은 이유와 함께 명시한다. 실행하지 않은 테스트를 통과했다고 작성하지 않는다.

## 테스트

- 문서만 변경한 경우에는 내용과 경로, 명령어의 정확성을 확인한다.
- 앱 코드나 빌드 설정 변경 시 `npm run build`로 프로덕션 빌드를 확인한다.
- 저장 및 단어 API 변경 시 `node scripts/check-vocabulary.mjs`로 저장소 분리와 API 요청을 모의 검증한다.
- JavaScript·Vue 코드 또는 ESLint 설정 변경 시 `npm run lint`를 실행한다. 자동 수정은 `npm run lint:fix`를 사용한다. 현재 `test` 스크립트는 없다.
- UI 변경 시 `npm run dev`로 관련 기능을 수동 확인한다. 단어 추가·수정·삭제, 검색·필터, 학습 상태, 새로고침 후 저장 유지 중 변경에 영향을 받는 흐름을 점검한다.
- 라우트 변경 시 `/` 대문 페이지, 상단 메뉴 및 영단어장 이동 버튼, `/vocabulary`·`/self-test`·`/word-game` 직접 접속, 새로고침, 404 화면을 확인한다. 정적 배포에서는 앱 경로를 `index.html`로 연결하는 서버 설정이 필요하다.
- AI UI 변경 시 성공·오류·타임아웃·취소와 기존 입력에 대한 제안 적용을 확인한다. 실제 n8n 연동 검증에는 실행 중인 n8n과 게시된 워크플로우가 필요하다.
