Feature: Auth flows (JWT-only, admin-provided password)

  Background:
    Given the system runs in stateless mode (no server sessions, no Redis)

  Scenario: Admin creates a user by invite with password
    Given admin is authenticated with ROLE_ADMIN
    When admin POSTs /api/v1/admin/invites with { email, name, role, password }
    Then the user is created and enabled immediately

  Scenario: User logs in and receives JWTs
    Given an enabled user exists with email and password
    When user POSTs /api/v1/auth/login with correct credentials
    Then accessToken and refreshToken are issued

  Scenario: User accesses an ADMIN-protected endpoint without ADMIN role
    Given a valid access token with ROLE_USER
    When user POSTs /api/v1/admin/invites
    Then the request is rejected with 403 Forbidden

  Scenario: User refreshes access token
    Given a valid refresh token
    When user POSTs /api/v1/auth/reissue with refreshToken
    Then a new access token is issued

  Scenario: User logout blacklists tokens
    Given valid access and refresh tokens
    When user POSTs /api/v1/auth/logout with tokens
    Then the provided tokens become blacklisted
    And subsequent access with those tokens is rejected with 401

  Scenario: Admin lists a user's tokens
    Given admin has a valid access token with ROLE_ADMIN
    When admin GETs /api/v1/admin/users/{id}/tokens
    Then a list of token strings is returned

  Scenario: Admin revokes a user's tokens
    Given admin has a valid access token with ROLE_ADMIN
    When admin POSTs /api/v1/admin/users/{id}/revoke-tokens
    Then all tokens for that user are blacklisted
