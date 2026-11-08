# 현재 작업 체크포인트

- 갱신일: 2026-11-08
- 상태: develop 대상 PR 제출 준비, 검증 완료

## 목표와 제약
- 오늘 작업 전체를 커밋·push하고 Kjandgo/WordThinker의 develop 대상 PR 생성.
- 사용자 백엔드 변경은 원문 그대로 포함. 기존 test/ 삭제 및 푸터 변경 포함.

## 진행
- 홈·준비 중 페이지, 상단 메뉴·프로필, 단어장 정렬·버튼·비모달 대화박스 개선.
- /api/auth/refresh 경로 및 ACCESS_TOKEN_EXPIRED 자동 갱신·1회 재시도 구현.
- 원격 develop fetch 완료. 기존 HEAD는 develop에 포함됨.

## 검증
- npm run lint 통과.
- node scripts/check-auth.mjs, node scripts/check-auth-expiry.mjs, node scripts/check-ai-workflow.mjs 통과.
- npm run build -- --outDir C:/Users/admin/AppData/Local/Temp/wordthinker-pr-20261108-build 통과.
- git diff --check 통과.
- 실제 브라우저 수동 검증, 서버 OAuth·JWT·쿠키 통합 검증 및 백엔드 빌드 미실행.

## 남은 연동 확인
- JwtFilter가 errorCode 객체와 message 객체를 연속 출력하여 유효한 단일 JSON이 아님. 프론트 response.json() 실패 시 자동 갱신되지 않음. 백엔드는 수정하지 않고 PR에 명시.
- 백엔드 확인 요청: 오류 응답을 errorCode와 message가 함께 있는 단일 JSON 객체로 반환하는 계약 필요. 다른 JWT 오류도 동일 확인 필요.
- 로그아웃 계약 미정으로 메뉴 비활성화 유지: [인계](../logout-api-handoff.md).
- 브랜치 커밋·push 및 develop 대상 PR 생성 후 URL 보고.

## 참고
- [이전 상세 작업 및 보존 기록](archive/2026-11-08-before-develop-pr.md)
