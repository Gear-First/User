# Error codes

user-service 인증/인가 flow 관련 에러


| code                 | http | message              |
|---------------------|------|----------------------|
| INVITE_DUPLICATE    | 409  | 이미 초대되었거나 가입된 이메일입니다 |
| INVITE_EXPIRED      | 410  | 초대 토큰이 만료되었습니다       |
| INVITE_USED         | 410  | 초대 토큰이 이미 사용되었습니다    |
| PASSWORD_WEAK       | 400  | 비밀번호 정책을 만족하지 않습니다   |
| AUTH_BAD_CREDENTIALS| 401  | 자격 증명이 올바르지 않습니다     |
| INVALID_CREDENTIALS   | 401  | 비밀번호를 다시 확인하세요       |
| USER_SOFT_DELETED   | 403  | 계정이 비활성화되었습니다        |
| USER_BLACKLISTED    | 403  | 블랙리스트에 의해 접근이 차단되었습니다 |
| EMAIL_NOT_VERIFIED    | 403  | 등록되지 않은 이메일 입니다|
| BLACKLIST_DUPLICATE | 409  | 이미 블랙리스트에 등록되어 있습니다  |
| BLACKLIST_NOT_FOUND | 404  | 블랙리스트 항목을 찾을 수 없습니다  |
| TOKEN_EXPIRED         | 401  | Access token expired |
| TOKEN_INVALID         | 401  | Access token invalid or tampered |
