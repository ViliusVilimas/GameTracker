Feature: User Login

  Rule: Input Validation and Authentication
  Scenario Outline: Login attempt results
  Given I have a login request with username "<username>" and password "<password>"
  When I send a POST request to login endpoint "/api/users/login"
  Then the login response status should be <status>

  Examples:
  | username      | password     | status |
  | usertest      | validPass123 | 200    |
  | usertest      | wrongPass    | 401    |
  |               | validPass123 | 404    |
  | usertest      |              | 404    |