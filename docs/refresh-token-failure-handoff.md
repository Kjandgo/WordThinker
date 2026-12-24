# Refresh token 검증 실패 연동 인계

## 필요한 사용자 동작
- refresh token이 만료되거나 유효하지 않을 때 재로그인 안내 페이지로 이동한다. 일반 비회원 접속과 서버 장애는 구분한다.

## 확인된 계약
- `POST /api/auth/refresh`는 쿠키가 없으면 401 `REFRESH_TOKEN_NOT_EXISTS`, `BadCredentialsException` 또는 `RedisException`이면 401 `INVALID_REFRESH_TOKEN`을 반환한다.
- 프론트는 위 오류 코드와 로그인 상황을 기준으로 안내 페이지로 이동한다. 네트워크 오류와 별도 서버 오류는 이동하지 않는다.

## 백엔드에 필요한 변경 또는 확인
- `parseRefreshToken`에서 발생할 수 있는 만료·서명 오류 등의 `JwtException`은 refresh 컨트롤러에서 현재 명시적으로 처리하지 않는다. 검증 실패에 일관된 401 `INVALID_REFRESH_TOKEN`을 반환하는지 확인하고 필요하면 처리한다.
- Redis 연결 장애를 `INVALID_REFRESH_TOKEN`으로 반환하면 프론트는 실제 토큰 검증 실패로 판단한다. 서비스 장애와 자격 증명 오류를 구분하는 응답이 필요하다.

## 프론트엔드 진행 상태
- 오류 코드 기반 안내 페이지와 모의 검증을 추가했다. 실제 서버·OAuth 연동은 미검증이다.
