# 회원 단어장 API 연동 인계

## 필요한 사용자 동작
- 비회원은 기존 로컬 단어장, 회원은 서버 단어장 사용. 추가·수정·삭제 및 학습.

## 확인된 계약
- 근거: 사용자 제공 명세 및 words/command/controller/WordsCommandController.java, words/query/controller/WordsQueryController.java.
- GET /api/words/select: WordDTO 배열. POST /api/words/insert, DELETE /api/words/delete: WordDTO 단일 본문, 성공 시 문자열.
- WordDTO: id(Long), word, meaning, example. 인증은 기존 apiFetch의 Bearer 토큰, 쿠키 및 만료 갱신 사용.
- PUT /api/words/update: { id: 수정 대상 서버 ID, word, meaning, example } 단일 WordDTO. 이전 값 래퍼 없음.

## 백엔드에 필요한 변경 또는 확인
- 사용자 명세와 WordsCommandController의 단일 WordDTO 수신 확인 완료.
- 회원 학습 상태 저장 계약이 없음. 영속화하려면 식별자와 상태 조회·변경 계약 필요.
- 실제 서버에서 /api/words/** 인증 및 credential CORS, OPTIONS 허용 확인 필요.

## 프론트엔드 진행 상태
- 비회원 저장 형식 보존. 회원 조회·추가·삭제 연결, 성공 후 반영, 오류·타임아웃·취소 처리. 인증 전환 시 이전 요청 취소 및 오래된 응답 배제.
- 회원 조회의 서버 ID를 유지하며 수정·삭제에 포함. 추가 성공 시 서버 목록 재조회로 ID 확보. 재조회 실패 시 중복 추가 대신 목록 재조회 안내.
- 회원 수정은 서버 성공 후 반영, 실패 시 기존 값 보존. 학습 상태는 요청에서 제외하며 메모리에서만 유지.
- lint, 임시 경로 프로덕션 빌드, check-vocabulary.mjs, check-auth-expiry.mjs 통과.
- 실제 OAuth·서버 데이터 연동 및 Chrome 수동 검증 미실행. 사용 가능한 Chrome 연결 도구 없음.
