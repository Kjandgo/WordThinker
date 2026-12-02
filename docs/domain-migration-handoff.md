# 도메인 변경 연동 인계

## 필요한 사용자 동작
- `https://longthink.cloud`에서 로그인하고 회원 단어장을 사용한다.

## 확인된 계약
- 프론트는 같은 공개 도메인으로 API 및 OAuth 요청을 보내고 `/oauth/callback`에서 인증을 완료한다.
- `wordthinker-be/src/main/java/com/kjandgo/wordthinker/config/AppConfig.java`의 CORS 허용 origin은 기존 `https://wordthinker.longthink.cloud`로 고정되어 있다.

## 백엔드에 필요한 변경 또는 확인
- CORS 허용 origin을 새 프론트 origin에 맞추고, `front.domain` 및 OAuth 리디렉션 설정을 확인한다.
- Google OAuth에 등록된 승인된 리디렉션 URI, 운영 환경변수와 쿠키 설정을 새 도메인 및 실제 배포 구성에 맞게 확인한다.

## 프론트엔드 진행 상태
- 프론트 배포 설정과 검색엔진 안내 주소를 새 도메인으로 변경했다.
- DNS, 인증서, 이미지 재배포 및 실제 로그인·API 연동은 운영 환경에서 확인해야 한다.
