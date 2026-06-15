package steps;

import io.cucumber.java.en.*;
import io.restassured.response.Response;
import static io.restassured.RestAssured.*;
import static org.junit.jupiter.api.Assertions.*;

public class LoginSteps {

    private Response response;
    private String requestBody;

    @Given("I have a login request with username {string} and password {string}")
    public void loginRequest(String username, String password) {

        requestBody = """
    {
        "username": "%s",
        "password": "%s"
    }
    """.formatted(username, password);
    }
    @When("I send a POST request to login endpoint {string}")
    public void i_send_post_request(String endpoint) {
        response = given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("http://localhost:8080" + endpoint);
    }

    @Then("the login response status should be {int}")
    public void response_status_should_be(int statusCode) {
        assertEquals(statusCode, response.getStatusCode());
    }
}