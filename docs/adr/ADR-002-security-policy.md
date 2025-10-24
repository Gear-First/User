# ADR-002-security-policy

> Status update (2025-10-24): 세션/Redis 기반 항목은 현재 구현에서 사용되지 않습니다. 본 ADR의 원안은 역사적 기록으로 유지하며, 현 시점의 운영 기준은 다음과 같습니다.
>
> - 인증: JWT Bearer 기반 Resource Server 단일 체인(/api/**, /admin/**)
> - 세션/Redis: 미사용 (Stateless)
> - CORS: 개발 기본 `http://localhost:5173` 허용. 운영은 환경변수 기반으로 제한 권장
> - CSRF: /api/** 비활성화
> - 토큰: Access 15m, Refresh 14d (회전 미도입, 블랙리스트 사용)
> - 비밀번호: 8+ (대/소/숫/특 각 1)
> - 블랙리스트: 토큰/사용자 차단 지원 (BlacklistFilter로 401/403 적용)
> - 로깅/감사: 민감정보 비로그, 실패 이벤트 기록 권장
>
> 상세는 `docs/reference/security-policy.md` 참고.

---

- CORS: http://localhost:5173만 허용(개발), 헤더(Authorization, Content-Type, X-CSRF-TOKEN), 메서드(GET, POST, PUT, PATCH, DELETE, OPTIONS), Credentials 허용(true)
- CSRF: 세션 경로 ON(쿠키: CookieCsrfTokenRepository withHttpOnlyFalse, 헤더: X-CSRF-TOKEN), /api/** OFF
- 쿠키: HttpOnly, SameSite=strict, (HTTPS) Secure
- 세션: Spring Session Redis, 타임아웃 30m
- 토큰: AT 15m, RT 14d(회전/블랙리스트)
- 비밀번호: 8+ (대문자/소문자/숫자/특수문자 각 1)
- 블랙리스트/삭제 시: 세션/RT 즉시 폐기
- 로깅/감사: 초대/수락/로그인 실패/삭제/블랙리스트
