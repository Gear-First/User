# UserService Postman Collection

UserService의 통합 플로우 테스트를 위한 Postman 컬렉션과 환경 파일

## 파일
- `UserService.postman_collection.json` : 전체 플로우(관리자 로그인 → 초대 → 초대 수락 → 유저 로그인 → 로그아웃/재발급 → 관리자 세션 관리 → 헬스체크) 요청 모음
- `UserService.local.postman_environment.json` : 로컬(H2) 실행용 환경 변수 세트

## 사전 준비
- 애플리케이션을 로컬에서 실행 (기본 포트 8080)
- 로컬 설정: `application-local-h2.yml`
  - 관리자 계정: `admin@gearfirst.local / Admin!234`
  - JWT 시크릿: 로컬 테스트용 값(운영 환경과 분리)
- 필요 시 메일/레디스 등 개발 도구 실행(docker-compose 등을 활용)

## Postman 가져오기
1. Postman에서 Import를 클릭
2. 아래 두 파일을 가져옵니다.
   - `UserService.postman_collection.json`
   - `UserService.local.postman_environment.json`
3. 우측 상단에서 환경(Environment)으로 `UserService - Local H2` 선택

## 변수 설명(환경)
- `baseUrl` : 기본 `http://localhost:8080`
- `adminEmail`, `adminPassword` : 관리자 로그인 정보(로컬 전용)
- `userEmail`, `userName`, `userRole`, `userPhone`, `userPassword` : 테스트용 신규 유저 정보
  - 비밀번호 예시 `Abcabc!234`는 대/소문자+숫자+특수문자 규칙을 만족하도록 구성됨(보안 정책 준수)
- `userId` : 관리자 세션 관리 API에서 사용할 유저 ID(필요 시 실제 값으로 수정)
- 실행 중에 다음 값이 자동 저장됩니다.
  - `adminAccessToken`, `adminRefreshToken`, `userAccessToken`, `userRefreshToken`, `inviteToken`, `inviteExpiresAt`

## 실행 순서(권장)
1. Admin → `Admin Login`
2. Admin → `Create Invite (ADMIN)`
3. User → `Accept Invite (Public)`
4. User → `User Login`
5. User → `Token Reissue` (선택)
6. User → `User Logout`
7. Admin - Session → `Get User Sessions (ADMIN)`, `Revoke User Sessions (ADMIN)` (선택)
8. Health → `Health Check`

## 응답 구조
애플리케이션은 공통 래퍼 `ApiResponse<T>`로 응답합니다.
- `status`: HTTP 상태 코드
- `success`: 성공 여부(Boolean)
- `message`: 메시지
- `data`: 페이로드 (로그인/초대/기타 결과)
