# WordThinker

Vue 3, Vite, Vue Router 기반의 개인 단어장입니다.

첫 화면은 WordThinker를 소개하는 대문 페이지이며 **영단어장으로 가기** 버튼으로 학습을 시작합니다. 상단 메뉴에서 **영단어**, **셀프 영단어테스트**, **영단어게임**으로 이동하며, 로고를 누르면 홈으로 돌아갑니다. 셀프 영단어테스트와 영단어게임은 현재 개발 중 안내 페이지입니다. 작은 화면에서는 상단 메뉴가 다음 줄에 표시됩니다.

단어 목록은 데스크톱에서 테이블, 화면 너비 600px 이하에서는 세로 카드로 표시하며 **영단어 가리기**, **뜻 가리기** 체크박스로 개별 학습할 수 있습니다. 하나라도 가리면 해당 단어의 예문도 숨깁니다. 검색·필터를 바꿔도 같은 단어의 가리기 상태는 유지되며, 새로고침하면 초기화됩니다. 태블릿에서는 테이블을 가로로 스크롤할 수 있습니다.

모바일에서는 상단 메뉴를 3열로 배치하고 단어 추가 버튼을 한 줄 전체 너비로 표시합니다. 검색·입력 필드는 16px 글자를 사용하며, 단어 입력창과 플래시카드 학습창은 화면 높이에 맞춰 내부 스크롤을 지원합니다. 공통 반응형 보완 스타일은 `src/assets/responsive.css`에 있습니다.

## 실행

영단어 페이지는 히어로 없이 단어장 제목과 **플래시카드 학습** 버튼으로 시작합니다. **새 단어 추가** 버튼은 전체 가리기 버튼과 같은 줄 오른쪽에 있습니다. 단어 추가·수정은 화면 오른쪽 아래에 배경을 가리지 않는 대화박스로 열리며 단어장과 함께 사용할 수 있습니다. Esc·취소·닫기 버튼으로 닫으며, 대화박스 밖 클릭으로는 닫히지 않습니다.

**영단어 전체 가리기**, **뜻 전체 가리기** 버튼은 현재 검색·필터 결과에 적용됩니다. 다시 누르면 해당 항목을 모두 표시하며, 개별 체크박스로도 조정할 수 있습니다. 학습 상태 버튼은 고정 크기이며 테이블 열 너비는 상태 전환에 따라 바뀌지 않습니다.

```sh
npm install
npm run dev
npm run build
npm run preview
```

## Vue 컨테이너 배포

로컬 배포 파일 `DockerFile`은 Node.js 22에서 `npm ci`와 빌드를 실행한 후 Nginx로 정적 파일을 제공합니다. 앱 경로는 `index.html`로 연결하므로 직접 접속과 새로고침을 지원합니다.

```sh
docker build -f DockerFile -t wordthinker-fe .
docker run -d --name wordthinker-fe -p 8080:80 wordthinker-fe
```

`http://localhost:8080`으로 접속합니다. AI 조회는 기본적으로 Docker Desktop 호스트의 `http://host.docker.internal:5678`에 연결합니다. 다른 n8n 서버는 실행 시 `-e N8N_BASE_URL=http://n8n:5678`처럼 지정하세요(끝에 `/` 없이 입력). 컨테이너 이름으로 연결하려면 두 컨테이너가 같은 Docker 네트워크에 있어야 합니다. Linux 호스트의 n8n에 연결할 때는 `--add-host=host.docker.internal:host-gateway` 옵션이 필요합니다. 기존 Compose의 n8n은 루프백에만 바인딩하므로 컨테이너에서 접근 가능한 별도 네트워크 구성이 필요할 수 있습니다. 실제 n8n 연결은 배포 환경에서 확인해야 합니다.

환경 파일은 빌드에 포함하지 않습니다. `N8N_BASE_URL`은 Nginx 시작 시 적용되며, Vite의 개발 프록시 대신 Nginx가 `/api/ai/word-meaning`을 `/webhook/word-meaning`으로 전달합니다. 공개 배포 시 기존 정적 배포 안내의 인증과 호출 제한을 적용하세요.

요청에 따라 `DockerFile`, `.dockerignore`, 신규 Docker Compose 파일과 `docker/`는 Git에서 제외합니다. 새 체크아웃에는 이 로컬 파일들이 포함되지 않으므로 별도로 보관해야 합니다. 이미 추적 중인 `docker-compose.yml`에는 ignore 규칙이 적용되지 않습니다.

## 구글 로그인

로그아웃 성공 시 프로필 영역이 180ms 동안 페이드 아웃한 뒤 구글 로그인 버튼이 페이드 인합니다. 기기의 동작 줄이기 설정에서는 효과를 생략합니다.

로그인 후 헤더에 `memberInfo.imgUrl`의 프로필 사진이 표시됩니다. 사진이 없거나 불러오지 못하면 사용자 이름 첫 글자로 대체합니다.

로그인 버튼은 Google 아이콘이 있는 원형 버튼입니다. 로그인 후 프로필 버튼을 누르면 계정 드롭다운이 열리며, 바깥 클릭·Esc·메뉴 밖으로 포커스 이동 시 닫힙니다. 로그아웃 버튼은 쿠키를 포함해 `POST /api/auth/logout`을 호출하며, 성공하면 메모리의 토큰과 회원 정보를 비웁니다. 요청 중 중복 클릭을 막고 실패하면 로그인 상태를 유지하며 재시도 안내를 표시합니다. HttpOnly 쿠키 만료는 서버가 처리합니다. 쿠키의 발급·삭제 Path가 같고 로그아웃 요청 경로를 포함해야 합니다. 현재 소스의 발급 Path(`/api/auth`)와 삭제 Path(`/`) 불일치는 백엔드 확인이 필요합니다.

헤더의 **구글로 로그인**은 기본적으로 `http://localhost:8080/oauth2/authorization/google`로 이동합니다. 백엔드 주소는 빌드 시 `VITE_BACKEND_URL`로 변경할 수 있습니다(비밀값 아님).

인증 후 백엔드는 HttpOnly refresh 쿠키를 설정하고 프론트의 `/oauth/callback`으로 이동시킵니다. 콜백은 `POST {백엔드 주소}/api/auth/refresh`를 `credentials: include`로 호출합니다. 현재 백엔드 응답 `{ accessToken, memberInfo }`를 사용하며, access token과 회원 정보는 Pinia 메모리에만 보관합니다. 일반 페이지 새로고침 시에도 refresh 요청으로 로그인 상태를 복원합니다. 발급 실패 시 콜백에서 재시도하거나 다시 로그인할 수 있습니다. 현재 단어장은 로그인 여부와 관계없이 기존 localStorage를 사용하며 서버 동기화는 포함하지 않습니다.

백엔드에는 프론트 origin에 대한 credential CORS 허용과 `front.domain` 설정이 필요합니다. 현재 확인된 개발 origin은 `http://localhost:5173`입니다. refresh 쿠키의 HttpOnly, Path(요청 경로 `/api/auth/refresh`를 포함해야 함), SameSite, Secure 설정은 백엔드가 담당하며 프론트는 쿠키를 읽거나 저장하지 않습니다. 쿠키의 Path는 포트를 구분하지 않고 해당 경로와 하위 경로에 적용됩니다. 운영 시 도메인·HTTPS 구성에 맞춘 쿠키/CORS 설정을 확인해야 합니다.

배포 서버는 `/oauth/callback`도 `index.html`로 연결해야 합니다. 백엔드 소스는 변경하지 않았습니다. 실제 구글 인증과 쿠키 연동은 실행 중인 백엔드 및 구글 OAuth 설정으로 별도 확인해야 합니다.

## 코드 검사 명령

```sh
npm run lint
npm run lint:fix
node scripts/check-auth.mjs
node scripts/check-auth-expiry.mjs
```

`check-auth-expiry.mjs`는 실제 Pinia 스토어와 API 클라이언트에 모의 서버 응답을 제공하여 만료 응답 자동 갱신, 동시 요청 공유, 요청 재시도, 실패·취소 처리를 검사합니다. 실제 서버의 JWT 검증은 포함하지 않습니다. 토큰 만료만으로 로그인 표시가 자동 해제되지는 않습니다.

백엔드의 인증이 필요한 요청에는 `src/services/api.js`의 `apiFetch('/api/경로', options)`를 사용합니다(Pinia 초기화 이후 호출). 반환값은 Fetch의 `Response`이며, 호출부에서 `response.ok`와 응답 본문을 처리합니다. 메모리의 토큰을 `Authorization: Bearer` 헤더에 넣고, `401`과 `errorCode: ACCESS_TOKEN_EXPIRED`를 함께 받으면 쿠키를 포함해 `POST /api/auth/refresh`로 갱신한 뒤 원래 요청을 한 번 재시도합니다. 동시에 발생한 갱신은 공유하며, 갱신 실패 시 세션을 초기화하고 최초 401 응답을 반환합니다. 재시도도 실패하면 해당 응답을 반환하고 반복하지 않습니다. 요청 본문·헤더·메서드를 보존하며 취소된 요청은 재시도하지 않습니다.

현재 단어장은 localStorage를 사용하여 연결할 보호 API가 아직 없습니다. 이후 백엔드 요청은 `apiFetch`를 통해 연결해야 자동 갱신이 적용됩니다. 인증 갱신 요청 자체와 별도 n8n AI 요청은 기존 클라이언트를 사용합니다.

`lint`는 JavaScript 권장 규칙과 Vue 3 필수 규칙으로 `.js`, `.mjs`, `.cjs`, `.vue` 파일을 검사합니다. 엄격한 동등 비교와 `const` 사용도 검사하며, 경고가 있으면 실패합니다. `lint:fix`는 자동 수정 가능한 문제를 수정하므로 실행 후 변경 내용을 확인하세요.

설정은 `eslint.config.js`에 있습니다. `src/`에는 브라우저 전역을, 루트 설정과 `scripts/`에는 Node.js 전역을 적용합니다. `node_modules/`, 빌드 결과, coverage, n8n 자료는 검사에서 제외합니다. 기존 코드의 포맷을 유지하기 위해 포맷 규칙은 강제하지 않습니다.

## 구조

- `src/App.vue`: 최상위 라우트 렌더링
- `src/router/index.js`: 브라우저 히스토리, 스크롤 복원, 페이지 제목
- `src/router/routes.js`: 라우트 정의 및 페이지 지연 로딩
- `src/layouts/DefaultLayout.vue`: 공통 헤더, 본문, 푸터
- `src/pages/`: 라우트별 화면
- `src/components/`: 재사용 UI 컴포넌트
- `src/composables/useVocabulary.js`: 단어 관리 및 브라우저 저장

## 라우트

페이지 높이나 페이드 전환에 따라 중앙 위치가 움직이지 않도록 스크롤바 여백을 양쪽에 일정하게 확보합니다. 미지원 브라우저에서는 세로 스크롤바 공간을 항상 유지합니다.

| 경로 | 화면 |
| --- | --- |
| `/` | 대문 페이지 및 영단어장 이동 버튼 |
| `/vocabulary` | 단어장 (추가, 수정, 검색, 필터, 학습) |
| `/self-test` | 셀프 영단어테스트 (개발 중) |
| `/word-game` | 영단어게임 (개발 중) |
| `/oauth/callback` | refresh 쿠키로 access token 발급 후 단어장 이동 |
| 그 외 | 404 및 단어장 복귀 링크 |

새 화면은 `src/pages/`에 추가하고 `src/router/routes.js`의 레이아웃 하위 라우트에 등록합니다. 공통 레이아웃의 모든 페이지는 첫 표시와 화면 전환 시 180ms 페이드 효과를 사용합니다. 화면 전환은 이전 본문 페이드 아웃 후 새 본문 페이드 인 순서로 진행하며, 헤더와 푸터는 유지합니다. 기기의 동작 줄이기 설정에서는 효과를 생략합니다.

HTML5 히스토리 모드를 사용하므로 배포 서버는 정적 파일 외의 앱 경로를 `index.html`로 연결해야 합니다. 그래야 직접 접속과 새로고침이 동작합니다.

기존 단어를 유지하기 위해 localStorage 키 `wordy-vocabulary-v1`은 계속 사용합니다.

## AI로 뜻 찾기 (n8n + Docker)

단어 추가/수정 창에서 영단어를 입력하고 **AI로 뜻 찾기**를 누르면 한국어 뜻과 영어 예문을 가져옵니다. 기존 입력이 있으면 제안을 확인하고 적용할 수 있습니다. 결과는 저장하기를 눌러야 저장됩니다.

### 연결 순서

1. Docker Desktop을 실행한 뒤 프로젝트 루트에서 `docker compose up -d`를 실행합니다.
2. `http://localhost:5678`에 접속하여 최초 관리자 계정을 만듭니다.
3. n8n에서 **Import from File**로 [`n8n/word-meaning.workflow.json`](n8n/word-meaning.workflow.json)을 가져옵니다.
4. **Look up with OpenAI** 노드에서 OpenAI credential을 생성/선택하고 자신의 OpenAI API 키를 저장합니다. 모델은 `gpt-4.1-mini`이며 JSON Body에서 변경할 수 있습니다. API 사용 비용은 해당 OpenAI 계정에 청구됩니다.
5. 워크플로우를 저장하고 **Publish**(구버전에서는 **Active**)합니다. 프론트는 테스트 URL이 아닌 `/webhook/word-meaning`을 호출합니다.
6. `npm run dev`로 프론트를 실행합니다. 이미 실행 중이었다면 Vite 설정 반영을 위해 재시작합니다.

API 키를 프론트 코드나 `VITE_*` 환경변수에 넣지 않습니다. n8n 데이터와 credential은 Docker의 `n8n_data` 볼륨에 보존됩니다. Compose는 로컬 PC의 5678 포트에만 바인딩합니다.

기본 연결은 `브라우저 → /api/ai/word-meaning → Vite 프록시 → http://localhost:5678/webhook/word-meaning → OpenAI`입니다. 개발/preview 모두 프록시를 사용하므로 브라우저 CORS 설정이 필요 없습니다. 다른 호스트를 사용할 때는 `.env.example`을 `.env.local`로 복사하고 `N8N_BASE_URL`을 바꾼 뒤 Vite를 재시작합니다. 프론트 개발 서버도 Docker 안에서 실행한다면 같은 네트워크의 `http://n8n:5678`을 사용합니다.

### 요청과 응답

의미 생성은 워크플로우 전체에서 하루 200회로 제한하며 한국 시간 자정에 초기화합니다. 유효한 AI 요청은 실패하거나 취소해도 횟수에 포함되고, 초과 요청은 AI 호출 없이 429와 안내 문구를 반환합니다. 횟수는 n8n static data에 저장하므로 활성화된 운영 웹훅을 사용해야 합니다. 동시 요청이 한도를 넘지 않도록 Compose의 운영 실행 동시성을 1로 설정했습니다.

기존 설치는 `docker compose up -d` 실행 후 수정된 JSON을 기존 워크플로우에 가져와 credential을 확인하고 저장 및 Publish하세요. 새 워크플로우를 만들면 기존 사용 횟수는 이어지지 않습니다.

```http
POST http://localhost:5678/webhook/word-meaning
Content-Type: application/json

{"word":"serendipity"}
```

성공 응답 예시:

```json
{
  "word": "serendipity",
  "meaning": "(명사) 뜻밖의 행운, 우연한 발견",
  "example": "It was pure serendipity that we met."
}
```

입력 오류는 400, 뜻을 찾을 수 없으면 422, AI 호출/응답 오류는 502와 `{"error":"안내 문구"}`를 반환합니다. AI 호출은 35초, 프론트 대기는 45초로 제한합니다. 단어를 바꾸거나 창을 닫으면 프론트 요청을 취소합니다(이미 시작한 AI 실행은 계속될 수 있습니다).

### 정적 배포 시

`npm run build` 결과에는 Vite 프록시가 포함되지 않습니다. 배포 서버에서 `/api/ai/word-meaning`을 n8n의 `/webhook/word-meaning`으로 프록시해야 합니다. 공개 서비스에서는 이 서버 경로에 사용자 인증과 호출 제한도 적용하세요. 예를 들어 같은 호스트의 nginx에는 다음 location을 설정합니다.

```nginx
location = /api/ai/word-meaning {
    proxy_pass http://127.0.0.1:5678/webhook/word-meaning;
    proxy_read_timeout 45s;
}
```

구성 참고: [n8n Webhook](https://docs.n8n.io/integrations/builtin/core-nodes/n8n-nodes-base.webhook/), [OpenAI Structured Outputs](https://developers.openai.com/api/docs/guides/structured-outputs).
