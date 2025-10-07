# ADR-001-auth-architecture-by-phases

## 결정: 세션 ⇒ JWT ⇒ OAuth(BFF) ⇒ SSO(IdP)

본 결정은 4단계로 점진적 고도화를 진행한다.
Phase1/2는 세션/JWT 병행, Phase3는 BFF 도입으로 토큰을 브라우저 밖으로 이동, Phase4에서 IdP(SSO) 분리로 발급자를 외부화한다.

---

## 공통 정책(전 단계 적용)

- 로그인 허용 조건
    - 구글 OIDC 성공 후 email_verified=true AND 로그인 email이 화이트리스트 초대 이메일과 일치해야 최종 허용.
- 식별자 원칙
    - 인증 고유 식별은 구글 sub 사용. 최초 OIDC 성공 시 초대 이메일 ↔ sub 1회 바인딩(users.google_sub 저장). 다른 sub로 시도 시 차단.
- 프로비저닝
    - JIT 금지. 초대 수락(Invite Accept)로 계정 활성화된 사용자만 OIDC 로그인 허용.
- 데이터 모델 보강
    - users.google_sub, users.provider('LOCAL'|'GOOGLE'), email_verified_at, last_oidc_login_at 필드 추가.
- 실패 대응/감사
    - 미수락·불일치·미검증은 403으로 거부(INVITE_REQUIRED, WHITELIST_MISMATCH, EMAIL_NOT_VERIFIED), 바인딩 충돌은 409(ACCOUNT_LINK_CONFLICT)
      기록(감사 로그).

---

## Phase1 — 세션 기반 로그인 구현 (기한: ~10/07, 늦어지면 10/08)

### 목표

- 화이트리스트 초대 ⇒ 비밀번호 설정 ⇒ 세션 로그인 사용자 흐름 완주.
- 보안 기본선: CSRF(ON), HttpOnly/SameSite=strict 쿠키, 세션 고정 방지.

### 범위(스코프)

- /admin/invites(초대 생성·메일 발송)
- /invites/accept(토큰 검증·비밀번호 설정·계정 활성화)
- /auth/login(세션), /logout
- 관리 기능: Soft Delete / Restore / Blacklist Add / Revoke - 조치 시 세션 즉시 무효화

### 기술 결정

- Spring Security formLogin + Session
- Spring Session Redis
- DB: H2(로컬), Flyway V1 적용
- CSRF: 세션 경로 ON, /api/** 제외
- CORS: http://localhost:5200(임시)만 허용
- 비밀번호: BCrypt 10–12
- 초대 토큰 48h(1회), 비번 재설정 토큰 30m

### Done 기준(AC)

- 초대⇒수락⇒로그인 MockMvc 통합 테스트 녹색
- Mailhog에서 초대/재설정 메일 수신 확인
- 블랙리스트/삭제 시 활성 세션 삭제 확인
- Swagger UI에서 엔드포인트 확인

### 리스크/완화

- 세션만으로는 모바일/API 한계 ⇒ Phase2에서 보완
- CSRF 누락 위험 ⇒ 테스트에 CSRF 케이스 포함

---

## Phase2 — JWT (Resource Server 유지) (기한: ~10/08)

### 목표

- /api/**를 OAuth2 Resource Server(JWT 검증) 로 보호(발급은 임시/내부).
- **웹(세션)**과 API(Bearer) 병행 운용.

### 범위(스코프)

- /auth/token(임시 발급), /auth/token/refresh, /auth/token/revoke
    - 임시 발급기는 Phase4에서 제거(SSO 전환)
- 리소스 서버 체인 추가: /api/** = CSRF OFF + JWT 인증
- 토큰 정책: AT 15m, RT 14d(회전/블랙리스트)

### 기술 결정

- spring-boot-starter-oauth2-resource-server 유지(분리 후에도 동일)
- issuer-uri/jwk-set-uri 프로파일 분리(IdP 교체 용이)
- RT 블랙리스트: Redis 등 간단 저장소

### Done 기준(AC)

- /api/** 보호: 유효 토큰만 200
- 리프레시 회전 성공, 이전 RT 폐기 확인
- 세션 경로와 병행 운용 테스트(세션 OK, Bearer OK)

### 리스크/완화

- 임시 발급기의 기술 부채 ⇒ Phase4에서 제거
- 권한 클레임 표준화 필요 ⇒ SCOPE_erp.*, ROLE_* 명명 고정

---

## Phase3 — BFF(Backend for Frontend) 도입 (기한: 10/09)

### 목표

- 브라우저는 세션 쿠키만 보유(토큰은 보관하지 않음).
- BFF가 구글 OIDC 클라이언트가 되어 로그인·세션 관리 및 화이트리스트 검증 책임.
- user-service(API)는 리소스 서버 역할만 유지.

### 범위(스코프)

- BFF 신규 모듈/서비스(bff-service)
- /oauth2/authorization/google 진입, /login/oauth2/code/* 리다이렉트 처리
- 성공 시 화이트리스트/초대/이메일검증 체크 - 통과 시 BFF 세션 수립
- API 호출 시 내부 Access Token 교환/전달(Bearer)
- user-service(API)
- 기존 리소스 서버 설정 유지
- /api/**는 BFF가 전달한 Bearer로만 접근

### 기술 결정

- BFF: spring-boot-starter-oauth2-client, spring-session-redis
- BFF ↔ API: Authorization: Bearer <access_token>
- 쿠키: HttpOnly / SameSite=strict / (HTTPS) Secure
- BFF 토큰 캐시: Redis 또는 InMemory TTL=15m

### Done 기준(AC)

## 상태

- 상태: 제안(accepted/working) — 단계별 인증 아키텍처를 4단계(세션 로그인, JWT, BFF, SSO)로 점진 이행하기로 결정.

## 결정(Decision)

서비스의 인증·인가 아키텍처를 단계별(phase-by-phase)로 도입한다:

- Phase 1: 전통적인 세션 기반 로그인(formLogin + Spring Session)으로 빠르게 시작해 계정/초대 흐름을 제공.
- Phase 2: API 보호를 위한 JWT 기반 Resource Server로 전환(앱 내부/내부 통신용).
- Phase 3: 외부 Web(및 SPA)용 BFF를 도입해 OAuth2/OIDC 흐름을 담당시키고, user-service는 리소스 서버로 집중.
- Phase 4: 외부 IdP(예: Google/AzureAD/Keycloak) 기반 SSO(최종 목표)로 통합.

이 결정은 점진적 마이그레이션, 최소한의 초기 구현, 그리고 향후 IdP 통합(원활한 전환)을 목표로 한다.

## 맥락(Context)

- 사용자 등록/초대(invite) 흐름이 필요하다. 초기에는 이메일/비밀번호와 invite 토큰을 통해 가입을 허용.
- 외부 로그인(IdP)도 사용 예정이며, 여러 provider(local/google 등)의 계정 링크와 충돌 처리(ACCOUNT_LINK_CONFLICT)가 필요하다.
- API는 내부/외부 소비자(서비스-사이 통신, BFF를 통한 SPA)를 모두 갖는다.

## 고려된 대안(Options considered)

1) 바로 IdP(SSO)로 시작
    - 장점: 단일 인증 소스, 외부 관리
    - 단점: 초기 개발/운영 복잡성, 빠른 출시 어려움

2) JWT-only로 시작
    - 장점: API 중심 서비스로 바로 확장 가능
    - 단점: 웹 세션 UX(로그인 유지, CSRF 등) 처리 필요, 초기 기능 구현 속도 저하

3) 단계적 접근(채택안)
    - 장점: 빠른 초기 출시(Phase1), 점진적 확장, 위험 완화
    - 단점: 단계 간 변환·호환성 고려 필요(토큰/세션 이관 등)

## 상세 설계 요약

- 사용자 식별: provider별 sub 사용(primary key는 internal user id, 외부 Id의 경우 users.google_sub 등으로 링크)
- 계정 초대/승인: invite 토큰과 이메일 검증(초대 만료시간, 재발급 정책)
- 에러/응답: INVITE_REQUIRED, EMAIL_NOT_VERIFIED, WHITELIST_MISMATCH(403), ACCOUNT_LINK_CONFLICT(409) 등 표준화된 에러 코드 사용
- 세션/쿠키(Phase1): CSRF ON, HttpOnly + SameSite=strict, HTTPS 권장
- JWT(Phase2): /api/**는 CSRF 비활성화, Authorization: Bearer <token>
- 토큰 TTL: AT 15m, RT 14d(예시)

## 마이그레이션 계획(Migration)

1. Phase1(빠른 출범)
    - formLogin + Spring Session 구현
    - 초대(invite) 흐름, Mailhog으로 메일 테스트
    - Swagger 문서 제공, MockMvc 기반 테스트 확보

2. Phase2(JWT 리소스 서버)
    - /api/** 보호를 위해 Resource Server 설정
    - RT 저장소(예: Redis) 구현(토큰 무효화/로그아웃 지원)
    - 토큰 발급/리프레시 엔드포인트(stub 또는 완전 구현)

3. Phase3(BFF)
    - BFF에서 OIDC client 설정, 브라우저 인증·세션 관리
    - BFF ↔ API: Authorization: Bearer <access_token>로 호출
    - 프론트엔드 UX 변경 최소화

4. Phase4(SSO/IdP 통합)
    - IdP(issuer-uri/jwk-set-uri)와 연동
    - Claim 매핑(roles, scopes) 및 권한 동기화
    - 사용자 계정 병합, id_token_hint 등 고려

## 보안·운영 고려사항

- 민감 정보: refresh token, session id, client secret 등은 별도 비밀관리(vault/KMS)에 보관
- TLS: 모든 트래픽은 HTTPS로 강제
- CORS/CSRF: Phase에 따라 설정 변경; /api/**는 JWT로 보호 시 CSRF 불필요, 브라우저 접근점은 CSRF 보호 필요
- 세션/토큰 무효화: Redis 등 중앙 저장소에서 토큰 블랙리스트/세션 관리
- 로깅/모니터링: 인증 실패, 비정상 로그인 시도, 토큰 재발급 이벤트 추적

## 후속 작업(이 문서에서 파생될 작업)

- OpenAPI 스펙 작성: `docs/api/auth-contract.yml` (이 파일)
- 운영/배포 플랜: `docs/mgmt/auth-task-plan.md`
- 레퍼런스: 에러 코드, 권한 목록(`docs/reference/*.md`)

## 결론(Consequences)

- 단계적 도입은 초기 출시 속도를 높이면서도 향후 IdP 통합을 가능하게 한다. 단, 단계 전환 시 사용자 계정 일관성과 토큰/세션 이관 전략이 필요하다.

## 부록: 표준 에러 코드(요약)

| code                  | http | 설명 |
|-----------------------|------|------|
| INVITE_REQUIRED       | 403  | 초대(invite)가 필요함 |
| EMAIL_NOT_VERIFIED    | 403  | 이메일 검증이 필요함 |
| WHITELIST_MISMATCH    | 403  | 초대/화이트리스트 불일치 |
| ACCOUNT_LINK_CONFLICT | 409  | 동일 이메일/계정 링크 충돌 |
