# 보안 정책 및 운영 가이드 (현재 기준: 2025-10-24)

이 문서는 현재 구현된 user-service의 보안 기준을 요약합니다. 과거 세션/Redis 기반 설정은 제거되었으며, 현재는 JWT 기반의 Resource Server만 사용합니다.

## 인증/인가 개요
- 인증 방식: Spring Security OAuth2 Resource Server (JWT Bearer)
- 보호 경로: `/api/**`, `/admin/**`
- 상태: Stateless (서버 세션 미사용 / Redis 미사용)
- 권한 매핑: JWT `authorities` 클레임을 그대로 사용(접두사 미추가), 예: `ROLE_ADMIN`

## 비밀번호/계정 생성
- 초대(Invite) 흐름: 관리자가 초대 생성 시 비밀번호까지 입력 → 사용자를 즉시 생성/활성화 (별도의 초대 수락 단계 없음)
- 비밀번호 정책: 8자 이상, 대문자/소문자/숫자/특수문자 각 1개 이상 포함 (정규식 검증)
- 해싱 알고리즘: BCrypt (Spring `PasswordEncoder`)

## JWT 및 키 관리
- 알고리즘: HS256 (로컬/테스트 기준) — `jwt.secret` 환경 속성 사용
- TTL: Access 15m, Refresh 14d (`application.yml`/`-local-h2.yml` 참고)
- 발급 클레임: `id`, `role`, `email`, `authorities`(roles 그대로)
- 운영 전환 가이드: 대칭키(HMAC) 대신 `issuer-uri` 또는 `jwk-set-uri`를 통한 공개키 검증으로 이관 권장
- 시크릿 관리: 소스코드 하드코딩 금지. 환경 변수/시크릿 매니저 사용

## CORS/CSRF
- CORS: SecurityConfig에서 전역 CORS 허용(프로덕션에서는 허용 오리진을 환경별로 제한 권장)
- CSRF: `/api/**` 리소스 서버 경로는 CSRF 비활성화 (Stateless Bearer 토큰)

## 블랙리스트 정책 및 로그아웃
- 토큰 블랙리스트: In-memory 보관(데모/로컬). `TokenBlacklistService`가 저장/검사
- 사용자 블랙리스트: 사용자 단위 차단 기능 제공
- 응답 규칙:
  - 블랙리스트된 토큰이면 401 (BlacklistFilter)
  - 블랙리스트된 사용자이면 403 (BlacklistFilter). 인증 단계/서비스 레이어에서 탐지 시 401로 반환될 수 있음(ErrorStatus.USER_BLACKLISTED)
- 로그아웃: 전달된 Access/Refresh 토큰을 블랙리스트 처리. Refresh는 재발급 저장소에서도 제거

## 로깅/감사
- 민감정보(비밀번호, 토큰, 개인정보) 로깅 금지
- 오류 시 표준 에러 응답 사용(`docs/reference/error-codes.md` 참고)

## Swagger/OpenAPI
- Swagger는 Bearer(JWT)만 문서화. 세션/쿠키 스킴 없음
- OpenAPI 스펙: `docs/api/auth-contract.yml`

## 운영 권고(추가)
- Redis/DB 기반의 토큰 저장·블랙리스트로 이관(고가용성)
- Refresh 토큰 회전(rotate) 도입 및 이전 RT 즉시 폐기
- 허용 오리진/헤더/메서드 등 CORS 세분화 설정
