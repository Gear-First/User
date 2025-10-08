# ADR-002-security-policy

- CORS: http://localhost:5173만 허용(개발), 헤더(Authorization, Content-Type, X-CSRF-TOKEN), 메서드(GET, POST, PUT, PATCH, DELETE, OPTIONS), Credentials 허용(true)
- CSRF: 세션 경로 ON(쿠키: CookieCsrfTokenRepository withHttpOnlyFalse, 헤더: X-CSRF-TOKEN), /api/** OFF
- 쿠키: HttpOnly, SameSite=strict, (HTTPS) Secure
- 세션: Spring Session Redis, 타임아웃 30m
- 토큰(Phase2): AT 15m, RT 14d(회전/블랙리스트)
- 비밀번호: 8+ (대문자/소문자/숫자/특수문자 각 1)
- 블랙리스트/삭제 시: 세션/RT 즉시 폐기
- 로깅/감사: 초대/수락/로그인 실패/삭제/블랙리스트
