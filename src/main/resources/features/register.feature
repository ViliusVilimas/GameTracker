Feature: User Registration

  Scenario: Cannot register duplicate username
    Given a registered user exists with username "test_duplicate_user" and password "validPass123"
    When I register another user with username "test_duplicate_user" and password "validPass123"
    Then the register response status should be 409

  Rule: Steam id should be 17 characters long, only numbers
  Scenario Outline: Steam ID format validation
    Given I have a register request with steam id "<steamId>"
    When I send a POST request to register endpoint "/api/users/register"
    Then the register response status should be <status>

    Examples:
      | steamId           | status |
      | 76561199039315425 | 201    |
      | 1234567890123456  | 400    |
      | 123456789012345678| 400    |
      | abc5678901234567a | 400    |
      | 7656119903931542! | 400    |

  Scenario: Successful user registration without steam id
    Given I have a register request without steam id
    When I send a POST request to register endpoint "/api/users/register"
    Then the register response status should be 201

  Rule: Password should be between 8-30 characters in length

  Scenario Outline: Password validation
    Given I have a register request with password "<password>"
    When I send a POST request to register endpoint "/api/users/register"
    Then the register response status should be <status>

    Examples:
      | password                         | status |
      | 1234567                          | 400    |
      | 12345678                         | 201    |
      | validPass1validPass1validPass1   | 201    |
      | validPass1validPass1validPass12  | 400    |

  Rule: Username should be maximum 30 characters in length

  Scenario Outline: Username validation
    Given I have a register request with username "<username>"
    When I send a POST request to register endpoint "/api/users/register"
    Then the register response status should be <status>

    Examples:
      | username                         | status |
      | test                             | 201    |
      | testryVeryVeryVeryVeryUsername   | 201    |
      | testyVeryVeryVeryVeryVeUsername  | 400    |