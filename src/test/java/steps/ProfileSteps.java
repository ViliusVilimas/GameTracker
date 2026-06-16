package steps;

import io.cucumber.java.en.*;
import io.restassured.response.Response;

import static io.restassured.RestAssured.*;
import static org.junit.jupiter.api.Assertions.*;

public class ProfileSteps {

    private Response response;
    private String requestBody;


    @Given("a user exists with username {string}")
    public void userExists(String username) {
        requestBody = """
        {
            "username": "%s",
            "password": "testpass123"
        }
        """.formatted(username);

        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/users/register");
    }

    @Given("I have a steam link request with steam id {string}")
    public void steamLinkRequest(String steamId) {
        requestBody = """
        {
            "steamId": "%s"
        }
        """.formatted(steamId);
    }

    @When("I send a POST request to link steam endpoint {string}")
    public void linkSteam(String endpoint) {
        response = given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post(endpoint);
    }

    @Then("the response status should be {int}")
    public void statusShouldBe(int status) {
        assertEquals(status, response.getStatusCode());
    }

}