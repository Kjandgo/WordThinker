# WordThinker

Vue 3, Vite, Vue Router 기반의 개인 단어장입니다.

첫 화면은 WordThinker를 소개하는 대문 페이지이며 **영단어장으로 가기** 버튼으로 학습을 시작합니다. 상단 메뉴에서 **영단어**로 이동하며, 로고를 누르면 홈으로 돌아갑니다. 영단어테스트는 직접 경로로 접속하여 저장한 단어의 뜻을 확인하고 맞힘 여부를 기록할 수 있습니다. 작은 화면에서는 상단 메뉴가 다음 줄에 표시됩니다.

첫 화면에서 단어 기록과 복습 방법을 안내하며 공유 버튼으로 사이트 링크를 공유하거나 복사할 수 있습니다. 검색 및 공유 미리보기를 위한 기본 설명은 `index.html`에 있습니다. 검색 노출을 보장하지 않으며, 서비스 공개 후 검색엔진 등록과 실제 색인 확인이 필요합니다.

`public/robots.txt`와 `public/sitemap.xml`은 공개 도메인 `https://longthink.cloud`를 기준으로 검색엔진에 홈, 단어장, 영단어테스트 경로를 안내합니다. 도메인이나 공개 경로가 바뀌면 함께 수정하세요.

검색 결과와 브라우저에 사용할 파비콘은 `public/favicon.png`입니다. 로고를 변경할 때 `public/favicon.svg`와 PNG를 함께 갱신하세요. 검색 결과 반영에는 배포 후 검색엔진의 재수집이 필요합니다.

단어 목록은 데스크톱에서 테이블, 화면 너비 600px 이하에서는 세로 카드로 표시하며 **영단어 가리기**, **뜻 가리기** 체크박스로 개별 학습할 수 있습니다. 하나라도 가리면 해당 단어의 예문도 숨깁니다. 검색·필터를 바꿔도 같은 단어의 가리기 상태는 유지되며, 새로고침하면 초기화됩니다. 창 너비가 줄면 테이블의 열 너비·좌우 여백·영단어 글자 크기가 점진적으로 줄어 가로 스크롤을 최소화합니다. 긴 단어·뜻·예문은 셀 안에서 줄바꿈합니다.

모바일에서는 상단 메뉴를 3열로 배치하고 단어 추가 버튼을 한 줄 전체 너비로 표시합니다. 검색·입력 필드는 16px 글자를 사용하며, 단어 입력창과 플래시카드 학습창은 화면 높이에 맞춰 내부 스크롤을 지원합니다. 공통 반응형 보완 스타일은 `src/assets/responsive.css`에 있습니다.

## 실행

단어 삭제 버튼을 누르면 삭제할 단어명이 표시된 확인 모달이 열립니다. 취소·Esc로 닫을 수 있으며, **삭제하기**를 누르면 삭제합니다. 삭제 중에는 중복 요청과 닫기를 막고, 실패하면 기존 단어를 유지하며 모달에 오류를 표시합니다.

단어 추가·수정 창은 180ms 동안 살짝 올라오며 나타나고 아래로 이동하며 사라집니다. 닫기·취소·Esc·저장 성공 시 같은 효과를 적용하며, 기기의 동작 줄이기 설정에서는 생략합니다.

영단어 페이지는 히어로 없이 단어장 제목과 **플래시카드 학습** 버튼으로 시작합니다. **새 단어 추가** 버튼은 전체 가리기 버튼과 같은 줄 오른쪽에 있습니다. 단어 추가·수정은 화면 오른쪽 아래에 배경을 가리지 않는 대화박스로 열리며 단어장과 함께 사용할 수 있습니다. Esc·취소·닫기 버튼으로 닫으며, 대화박스 밖 클릭으로는 닫히지 않습니다.

**영단어 전체 가리기**, **뜻 전체 가리기** 버튼은 현재 검색·필터 결과에 적용됩니다. 다시 누르면 해당 항목을 모두 표시하며, 개별 체크박스로도 조정할 수 있습니다. 학습 상태 버튼은 고정 크기이며 테이블 열 너비는 상태 전환에 따라 바뀌지 않습니다.

```sh
npm install
npm run dev
npm run build
npm run preview
```

## Vue 컨테이너 배포

로컬 배포 파일 `Dockerfile`은 Node.js 22에서 `npm ci`와 빌드를 실행한 후 Nginx로 정적 파일을 제공합니다. 앱 경로는 `index.html`로 연결하므로 직접 접속과 새로고침을 지원합니다.

```sh
docker build -t wordthinker-fe .
docker run -d --name wordthinker-fe -p 8080:80 wordthinker-fe
```

Docker 이미지는 기본적으로 `https://longthink.cloud`를 백엔드 요청 주소로 빌드하며, 해당 도메인의 Nginx가 API와 OAuth 요청을 백엔드로 전달합니다. 다른 주소가 필요하면 빌드 시 `docker build --build-arg VITE_BACKEND_URL=https://api.example.com -t wordthinker-fe .`처럼 지정합니다. Vite 환경변수는 빌드 결과에 포함되므로 변경하려면 이미지를 다시 빌드해야 하며 비밀값을 넣으면 안 됩니다. Docker 외의 개발 빌드에서 주소를 지정하지 않으면 `http://localhost:8080`을 사용합니다.

환경 파일은 빌드에 포함하지 않습니다.

Dockerfile의 Nginx 설정은 `longthink.cloud`의 80번 요청을 HTTPS로 전환하고 443번에서 정적 파일을 제공하며 API와 OAuth 요청을 `10.0.6.94:8080`으로 프록시합니다. ECS 포트 매핑과 네트워크에서 해당 포트와 백엔드 연결을 허용해야 합니다. 이 사설 IP가 변경되면 설정을 갱신하고 이미지를 다시 빌드해야 합니다.

설정 적용 전 `/etc/letsencrypt/live/longthink.cloud/`에 인증서와 개인 키가 있어야 합니다. 최초 발급 시에는 443 설정 없이 80번 포트에서 `/.well-known/acme-challenge/`를 `/var/www/certbot`으로 제공하도록 임시 설정한 후, 예를 들어 `certbot certonly --webroot -w /var/www/certbot -d longthink.cloud`로 발급합니다. 이후 전체 설정을 적용하고 `nginx -t`로 확인한 뒤 Nginx를 재시작 또는 reload하세요. 인증서 갱신 후에도 Nginx reload가 필요합니다. 실제 포트나 인증서 경로가 다르면 설정을 수정하세요.

`Dockerfile`과 `.dockerignore`는 Git에서 관리할 수 있습니다. 신규 Docker Compose 파일과 `docker/`는 로컬 설정으로 Git에서 제외합니다.

## 구글 로그인

초기 세션 확인 중에는 헤더와 로그인 확인 화면을 먼저 표시하며, 확인 후 본문으로 부드럽게 전환합니다. 로그인·로그아웃 시 헤더와 본문은 180ms 페이드 및 작은 이동 효과로 전환하며, 단어 조회 중 화면에서 목록으로도 페이드합니다. 기존 로그인 상태에서 토큰을 갱신할 때는 프로필을 유지합니다. 기기의 동작 줄이기 설정에서는 효과를 생략합니다.

로그아웃 성공 시 프로필 영역이 180ms 동안 페이드 아웃한 뒤 구글 로그인 버튼이 페이드 인합니다. 기기의 동작 줄이기 설정에서는 효과를 생략합니다.

로그인 후 헤더에 `memberInfo.imgUrl`의 프로필 사진이 표시됩니다. 사진이 없거나 불러오지 못하면 사용자 이름 첫 글자로 대체합니다.

로그인 버튼은 Google 아이콘이 있는 원형 버튼입니다. 로그인 후 프로필 버튼을 누르면 계정 드롭다운이 열리며, 바깥 클릭·Esc·메뉴 밖으로 포커스 이동 시 닫힙니다. 로그아웃 버튼은 쿠키를 포함해 `POST /api/auth/logout`을 호출하며, 성공하면 메모리의 토큰과 회원 정보를 비웁니다. 요청 중 중복 클릭을 막고 실패하면 로그인 상태를 유지하며 재시도 안내를 표시합니다. HttpOnly 쿠키 만료는 서버가 처리합니다. 쿠키의 발급·삭제 Path가 같고 로그아웃 요청 경로를 포함해야 합니다. 현재 소스의 발급 Path(`/api/auth`)와 삭제 Path(`/`) 불일치는 백엔드 확인이 필요합니다.

헤더의 **구글로 로그인**은 기본적으로 `http://localhost:8080/oauth2/authorization/google`로 이동합니다. 백엔드 주소는 빌드 시 `VITE_BACKEND_URL`로 변경할 수 있습니다(비밀값 아님).

인증 후 백엔드는 HttpOnly refresh 쿠키를 설정하고 프론트의 `/oauth/callback`으로 이동시킵니다. 콜백은 `POST {백엔드 주소}/api/auth/refresh`를 `credentials: include`로 호출합니다. 현재 백엔드 응답 `{ accessToken, memberInfo }`를 사용하며, access token과 회원 정보는 Pinia 메모리에만 보관합니다. 일반 페이지 새로고침 시에도 refresh 요청으로 로그인 상태를 복원합니다. 발급 실패 시 콜백에서 재시도하거나 다시 로그인할 수 있습니다. 회원은 서버 단어장을 사용하며 비회원 단어장과 자동 병합하지 않습니다.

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

비회원은 기존 `wordy-vocabulary-v1` localStorage를 사용하고, 회원은 `GET /api/words/select`, `POST /api/words/insert`, `DELETE /api/words/delete`를 `apiFetch`로 호출합니다. 회원 단어는 localStorage를 읽거나 쓰지 않습니다. 로그인 시 비회원 단어를 자동 업로드하지 않으며 로그아웃하면 기존 비회원 단어장을 다시 표시합니다. 초기에는 세션 확인 화면을 표시하고 복원이 끝나면 단어장을 렌더링합니다. 요청 실패 시 로컬 단어장으로 대체하지 않고 오류와 재조회 버튼을 표시합니다.

회원 단어 수정은 `PUT /api/words/update`에 `{ id, word, meaning, example }` 단일 WordDTO를 전달합니다. `id`는 조회한 서버 단어 ID이며 나머지는 수정할 내용입니다. 성공 응답 후 목록을 변경하고 실패하면 기존 단어와 입력창을 유지합니다. 삭제에도 서버 ID를 포함합니다. 추가 성공 후에는 목록을 재조회해 새 단어의 서버 ID를 받습니다. 재조회 실패 시 재추가 대신 목록 재조회를 안내합니다. 비회원 수정은 기존 localStorage에 저장합니다. 회원 학습 상태는 메모리에만 유지되며 다시 조회하면 초기화됩니다. 자세한 의존성은 [API 인계](../docs/member-vocabulary-api-handoff.md)를 참고하세요. 저장 분리 모의 검증: `node scripts/check-vocabulary.mjs`.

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
| `/self-test` | 영단어테스트 |
| `/word-game` | 영단어게임 (개발 중) |
| `/oauth/callback` | refresh 쿠키로 access token 발급 후 단어장 이동 |
| 그 외 | 404 및 단어장 복귀 링크 |

새 화면은 `src/pages/`에 추가하고 `src/router/routes.js`의 레이아웃 하위 라우트에 등록합니다. 공통 레이아웃의 모든 페이지는 첫 표시와 화면 전환 시 180ms 페이드 효과를 사용합니다. 화면 전환은 이전 본문 페이드 아웃 후 새 본문 페이드 인 순서로 진행하며, 헤더와 푸터는 유지합니다. 기기의 동작 줄이기 설정에서는 효과를 생략합니다.

HTML5 히스토리 모드를 사용하므로 배포 서버는 정적 파일 외의 앱 경로를 `index.html`로 연결해야 합니다. 그래야 직접 접속과 새로고침이 동작합니다.

기존 단어를 유지하기 위해 localStorage 키 `wordy-vocabulary-v1`은 계속 사용합니다.

단어 추가·수정 창에서 영단어와 뜻을 직접 입력합니다. 예문은 선택 항목입니다.
