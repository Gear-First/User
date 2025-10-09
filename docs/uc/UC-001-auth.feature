Feature: Auth flows (invite, accept, login, admin actions)

  Background:
    Given system has Redis and Mail service available

  Scenario: Admin sends an invite
    Given admin is authenticated
    When admin POSTs /admin/invites with valid payload
    Then an invite token is created with TTL 48h
    And an email is sent to the invited address

  Scenario: User accepts invite and sets password
    Given a valid and unused invite token
    When user POSTs /invites/accept with strong password
    Then a user account is created/enabled
    And invite is marked as used

  Scenario: Session login succeeds
    Given an enabled user
    When user POSTs /auth/login with correct credentials
    Then server-side session is established

  Scenario: Admin soft-deletes a user
    Given an active user
    When admin DELETEs /admin/users/{id} with reason
    Then user status becomes SOFT_DELETED
    And all sessions/tokens are revoked

  Scenario: Admin restores a soft-deleted user
    Given a user in SOFT_DELETED status
    When admin POSTs /admin/users/{id}/restore
    Then user status becomes ACTIVE

  Scenario: Admin blacklists a user
    Given an active user
    When admin POSTs /admin/blacklist with reason (and optional expiry)
    Then a blacklist entry is created
    And the user cannot log in
    And existing sessions/tokens are revoked

  Scenario: Admin revokes blacklist
    Given an active blacklist entry
    When admin POSTs /admin/blacklist/{id}/revoke
    Then the entry is revoked
    And the user may log in again (status ACTIVE)

  Scenario: User receives JWT on login
    Given an enabled user
    When user POSTs /auth/login with correct credentials
    Then a JWT access token and refresh token are issued

  Scenario: User accesses protected resource with JWT
    Given a valid JWT access token
    When user GETs /api/protected-resource with Authorization header
    Then the resource is returned

  Scenario: User refreshes JWT token
    Given a valid refresh token
    When user POSTs /auth/token/refresh
    Then a new access token is issued

  Scenario: User logout invalidates refresh token
    Given a valid refresh token
    When user POSTs /auth/logout
    Then the refresh token is revoked
    And access with the old token is denied

  Scenario: Expired or invalid JWT is rejected
    Given an expired or tampered JWT
    When user accesses any protected endpoint
    Then the request is rejected with 401 Unauthorized

  Scenario: Admin can view active sessions/tokens for a user
    Given an active user
    When admin GETs /admin/users/{id}/sessions
    Then a list of active sessions/tokens is returned

  Scenario: Admin forcibly revokes a user's token/session
    Given an active user with valid tokens
    When admin POSTs /admin/users/{id}/revoke-session
    Then all tokens/sessions for the user are revoked
    And the user is logged out from all devices
