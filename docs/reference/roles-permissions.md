(Reference: roles and authorities used in user-service)

# Roles & Permissions

현재 시스템은 JWT 기반 Resource Server로 동작하며, 인가 판단 시 JWT의 `authorities` 클레임을 그대로 사용합니다(접두사 미추가). 즉, 토큰에 포함된 문자열이 Spring 권한으로 매핑됩니다.

## Roles (authorities claim)
- ROLE_ADMIN: 시스템 관리자, 초대/토큰 관리/조회 등 전체 권한
- ROLE_BRANCH: 대리점 관리자, 지점 관련 리소스 관리
- ROLE_WAREHOUSE: 창고 관리자

권장: 비즈니스 확장 시 역할을 세분화하되, 토큰 발급 시 `authorities`에 필요한 최소 권한만 포함하세요.

## Scopes
현재 인가에는 scope를 사용하지 않습니다. 향후 외부 IdP 연동 시 다음 네이밍을 예약합니다.
- SCOPE.read: 읽기 전용 API 접근 권한 (예약)
- SCOPE.write: 쓰기 가능한 API 접근 권한 (예약)

Note: 운영에서 권한/스코프를 혼용할 경우 naming 충돌을 피하기 위해 접두사를 일관되게 유지하세요(예: ROLE_*, SCOPE_*).
