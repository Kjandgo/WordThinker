# 현재 작업 체크포인트

- 갱신일: 2026-11-10
- 상태: PR #5 제출 완료, 향후 PR 기본 대상 develop 지침 기록

- 사용자 선호: 다음 PR부터 기본 대상은 `develop`. 루트 및 프론트 AGENTS.md에 영구 규칙으로 반영.
- 제출한 PR: https://github.com/Kjandgo/WordThinker/pull/5 (base: develop). 병합 미실행.

## 진행
- 로그인 hover 안내 유지. AppHeader.vue 프로필 메뉴에 로그아웃 연결.
- services/auth.js에서 POST /api/auth/logout, credentials 및 Bearer 전송.
- stores/auth.js에서 성공 시 메모리 세션 정리, 실패 안내·재시도, 중복 방지, 15초 제한, refresh 경합 방지.
- README 및 [로그아웃 인계](../logout-api-handoff.md) 갱신.

## 검증
- npm run lint 통과.
- node scripts/check-logout.mjs, check-auth.mjs, check-auth-expiry.mjs 통과.
- npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-logout-build 통과.
- 브라우저는 이전 연결 시 Browser is not available: iab. 화면 수동 확인 및 실제 서버 쿠키 통합 검증 미실행.

## 제약과 남은 연동
- 백엔드 AuthController.java, AuthService.java, AuthServiceImpl.java 기존 변경 원문 보존. 백엔드는 수정하지 않음.
- OAuthSuccessHandler 쿠키 발급 Path /api/auth와 logout 삭제 Path / 불일치. 새 쿠키는 logout에 전달되지만 삭제 경로가 달라 백엔드 조정 필요.
- JwtFilter의 logout Bearer 검사 및 만료 토큰 처리 확인 필요. 자세한 사항은 인계 참조.
- 이전 PR와 미완료 연동 기록: [이전 체크포인트](archive/2026-11-10-before-login-hint.md).

## PR 준비 검증
- origin/develop fetch 후 HEAD와 동일 기준 확인.
- 프론트 lint, check-logout/auth/auth-expiry/ai-workflow, 임시 경로 프로덕션 빌드 통과.
- 백엔드 gradlew.bat compileJava --no-daemon 통과. 서버·Redis·OAuth 통합 테스트 미실행.
- git diff --check 프론트·문서 통과. 백엔드 기존 AuthController 공백 경고는 원문 보존.
- 사용자 백엔드 변경 4개 파일 전체 포함. 세션별 Redis 키 변경 및 알려진 연동 문제는 인계 문서 참조.
- 브랜치 feat/login-tooltip-logout-20261110에서 develop 대상 PR 제출.
