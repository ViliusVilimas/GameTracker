Feature: Steam profile linking and user information retrieval

  Scenario: Link Steam profile to existing user
    Given a user exists with username "testuserlinking"
    And I have a steam link request with steam id "76561199039315425"
    When I send a POST request to link steam endpoint "/api/users/testuserlinking/link-steam"
    Then the response status should be 200

