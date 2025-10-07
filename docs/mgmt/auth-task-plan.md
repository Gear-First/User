# Auth Implementation - Task Plan

## Day 1
- [ ] docs 인덱스/ADR/UC/API/에러코드/역할 문서 생성
- [ ] Flyway V1 스켈레톤 및 H2(PostgreSQL mode) 부팅 확인
- [ ] SecurityConfigSession 기본(세션/CSRF/CORS) + Swagger 부팅

## Day 2
- [ ] /admin/invites, /invites/accept, /auth/login 구현 + MockMvc 테스트
- [ ] Redis/Mailhog 연동 확인

## Day 3
- [ ] /admin/users/{id} delete, /restore, /admin/blacklist, /revoke 구현 + 테스트
- [ ] 문서/Swagger 동기화, 에러코드 반영, 최종 리드미 정리
