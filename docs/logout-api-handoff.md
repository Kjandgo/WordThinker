# 로그아웃 API 연동 인계

## 확인된 계약과 구현
- POST /api/auth/logout, credentials: include 및 메모리 access token의 Bearer 헤더 전송.
- 204 등 성공 응답 시 Pinia 토큰·회원 정보 정리. 본문 파싱 없음.
- 실패 시 상태 유지 및 재시도 안내. 중복 클릭 방지, 15초 타임아웃.
- 진행 중 refresh 완료 후 logout 호출, logout 중 새 refresh 차단.

## 백엔드 확인 필요
- OAuthSuccessHandler 쿠키 발급 Path는 /api/auth, AuthController 로그아웃 삭제 Path는 /임.
- 새 발급 쿠키는 /api/auth/logout에 전달되지만 삭제 Path가 달라 기존 쿠키가 만료되지 않음. 이전 /api/auth/refresh 쿠키도 별도 만료 처리 필요.
- 발급과 삭제 Path를 동일하게 맞추고 두 API 경로를 포함해야 함. 기존 Path 쿠키의 만료 처리도 필요.
- JwtFilter는 logout에도 유효한 Bearer 토큰을 요구함. 만료 토큰의 로그아웃 허용 또는 갱신 계약 확인 필요. 현재 만료 오류 본문은 연속 JSON이라 일반 API 자동 갱신도 실패할 수 있음.
- 백엔드 파일 내용은 수정하지 않음.

## 검증
- check-logout.mjs: credentials·Bearer, 204, 중복 방지, refresh 경합, 실패 상태 보존 및 재시도 통과.
- 실제 서버 쿠키 만료·OAuth 통합 검증은 미실행.

## PR 전 백엔드 검토 (2026-11-10)
- 사용자 변경으로 OAuth 세션별 sid 및 Redis 키 RT:memberId:sid 추가됨. refresh와 logout도 같은 키 사용.
- logout에서 Redis 조회 결과가 null일 때 redisRefreshToken.equals(refreshToken)에서 NPE 가능. null 안전 비교 필요.
- 기존 sid 없는 3개 필드 subject는 split의 [3] 접근 시 예외 가능. 세션 전환 정책과 subject 검증 필요.
- 새 발급 Path는 /api/auth이므로 요청 전달은 해결됐으나 삭제 Path /와 불일치는 남음.
- 위 항목은 백엔드 원문을 보존하고 PR 검토 사항으로 전달.
