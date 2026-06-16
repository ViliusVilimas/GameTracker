package steps;

import io.cucumber.java.en.*;
import io.restassured.response.Response;
import static io.restassured.RestAssured.*;
import static org.junit.jupiter.api.Assertions.*;

public class RegisterSteps {

    private Response response;
    private String requestBody;
    private String currentUser;

    @Given("I have a register request with steam id {string}")
    public void steamId(String steamId) {
        currentUser = "test_" + System.nanoTime();

        requestBody = """
    {
        "username": "%s",
        "password": "testpass123",
        "steamId": "%s"
    }
    """.formatted(currentUser, steamId);
    }
    @Given("I have a register request without steam id")
    public void withoutSteamId() {
        currentUser = "test_" + System.nanoTime();
        requestBody = """
        {
        "username": "%s",
        "password": "testpass123"
        }
        """.formatted(currentUser);
    }

    @Given("I have a register request with password {string}")
    public void withPassword(String password) {
        currentUser = "test_" + System.nanoTime();
        requestBody = """
            {
                "username": "%s",
                "password": "%s"
            }
            """.formatted(currentUser, password);
    }

    @Given("I have a register request with username {string}")
    public void withUsername(String username) {
        requestBody = """
            {
                "username": "%s",
                "password": "validPass123"
            }
            """.formatted(username);
    }
    @Given("a registered user exists with username {string} and password {string}")
    public void registeredUserExists(String username, String password) {
        String body = """
        {
            "username": "%s",
            "password": "%s"
        }
        """.formatted(username, password);

        given()
                .contentType("application/json")
                .body(body)
                .when()
                .post("/api/users/register");
    }

    @When("I register another user with username {string} and password {string}")
    public void registerAnotherUser(String username, String password) {
        requestBody = """
        {
            "username": "%s",
            "password": "%s"
        }
        """.formatted(username, password);

        response = given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/users/register");
    }

    @When("I send a POST request to register endpoint {string}")
    public void i_send_post_request(String endpoint) {
        response = given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post(endpoint);
    }

    @Then("the register response status should be {int}")
    public void response_status_should_be(int statusCode) {
        assertEquals(statusCode, response.getStatusCode());
    }

    @Then("the register response should contain message {string}")
    public void response_should_contain_message(String message) {
        String actual = response.jsonPath().getString("data.message");
        assertEquals(message, actual);
    }
}