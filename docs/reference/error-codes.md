# Error codes

현재 user-service가 사용하는 표준 에러 코드 목록입니다. (기준일: 2025-10-24)

다음 표는 코드 베이스의 `ErrorStatus` 열거형과 일치합니다.

| code                              | http | message |
|-----------------------------------|------|---------|
| VALIDATION_REQUEST_MISSING_EXCEPTION | 400 | 요청 값이 입력되지 않았습니다. |
| INVALID_INVITE_TOKEN              | 400 | 유효하지 않은 초대 토큰입니다. |
| INVITE_PASSWORD_POLICY            | 400 | 비밀번호 정책을 위반하였습니다. 8자 이상, 대/소/숫/특수문자 각 1개 이상 포함해야 합니다. |
| INVALID_PASSWORD                  | 400 | 비밀번호가 올바르지 않습니다. |
| INVALID_EMAIL                     | 400 | 이메일 형식이 올바르지 않습니다. |
| INVALID_TOKEN                     | 400 | 유효하지 않은 토큰입니다. |
| USER_UNAUTHORIZED                 | 401 | 인증되지 않은 사용자입니다. |
| AUTH_BAD_CREDENTIALS              | 401 | 자격 증명이 올바르지 않습니다. |
| TOKEN_EXPIRED                     | 401 | 액세스 토큰이 만료되었습니다. |
| TOKEN_INVALID                     | 401 | 액세스 토큰이 유효하지 않거나 손상되었습니다. |
| USER_BLACKLISTED                  | 401 | 차단된 사용자입니다. 관리자에게 문의하세요. |
| NOT_FOUND_MEMBER_EXCEPTION        | 404 | 존재하지 않는 사용자 입니다. |
| USER_NOT_FOUND                    | 404 | 존재하지 않는 사용자입니다. |
| INVITE_ALREADY_USED               | 409 | 이미 사용된 초대입니다. |
| INVITE_EXPIRED                    | 409 | 만료된 초대입니다. |
| INVITE_EMAIL_DUPLICATE            | 409 | 이미 초대되었거나 가입된 이메일입니다. |
| FAIL_UPLOAD_EXCEPTION             | 500 | 파일 업로드 실패하였습니다. |

참고: 일부 과거 문서에 나타나는 `INVITE_EXPIRED(410)`, `USER_BLACKLISTED(403)` 등은 현재 구현과 일치하지 않습니다. 위 표를 기준으로 사용하세요.
