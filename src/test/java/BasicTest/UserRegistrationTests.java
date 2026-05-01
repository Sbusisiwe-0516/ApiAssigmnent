package BasicTest;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

public class UserRegistrationTests {

    String BaseURL = "https://ndosiautomation.co.za/APIDEV";
    String registeredUserId;
    String adminToken;
    @Test
    public void UserRegistrationTests() {


        String registerUserPath = "/register";


        //declare the payload
        String userRegistrationPayload = "{\n" +
                "  \"firstName\": \"Tshifhiwa\",\n" +
                "  \"lastName\": \"Rambau\",\n" +
                "  \"email\": \"Group29Test@test.com\",\n" +
                "  \"password\": \"1234567!\",\n" +
                "  \"confirmPassword\": \"1234567!\",\n" +
                "  \"groupId\": \"c1ce77c4-bd1a-42ae-901f-fc3e534c55b8\"\n" +
                "}";
        //the response that we are expecting
        Response response = RestAssured.given()//loading the info like the headers just like in postman
                .baseUri(BaseURL)
                .basePath(registerUserPath)
                .header("Content-Type", "application/json")
                .body(userRegistrationPayload)
                .log().all()//log all the results for troubleshooting
                .post() //post method
                .then().extract().response();
        //asserting
        int responseStatusCode = response.getStatusCode();//declaring the response status
        System.out.println("Status Code: " + responseStatusCode);
        System.out.println(("Response Body: " + response.getBody().asString()));
        Assert.assertEquals(responseStatusCode, 201, "Expected status code 200");

        registeredUserId = response.jsonPath().getString("data.id");//calling registered user id

    }

        @Test (priority = 2)
        public void adminLoginTest() {

            String loginPath = "/login";
            String adminLoginPayload = "{\n" +
                    "  \"email\": \"admin@gmail.com\",\n" +
                    "  \"password\": \"@12345678\"\n" +
                    "}";

            Response response = RestAssured.given()
                    .baseUri(BaseURL)
                    .basePath(loginPath)
                    .header("Content-Type", "application/json")
                    .body(adminLoginPayload)
                    .log().all()
                    .post()
                    .then().extract().response();

            int responseStatusCode = response.getStatusCode();
            System.out.println("Status Code: " + responseStatusCode);
            System.out.println(("Response Body: " + response.getBody().asString()));
            Assert.assertEquals(responseStatusCode, 200, "Expected status code 200");

            adminToken = response.jsonPath().getString("data.token");
    }
    @Test (priority = 3)
    public void approveUser(){

        String approveUserPath = "/admin/users/"+registeredUserId+"/approve";

        Response response = RestAssured.given()
                .baseUri(BaseURL)
                .basePath(approveUserPath)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .log().all()
                .put()
                .then().extract().response();

        System.out.println(("Response Body: " + response.getBody().asString()));

    }
    @Test(priority = 4)
    public void changeUserRoleToAdmin() {

        // Define the API path for changing user role
        String changeRolePath = "/admin/users/" + registeredUserId + "/role";

        // Create the payload specifying the new role
        String changeRolePayload = "{\n" +
                "  \"role\": \"admin\"\n" +
                "}";

        // Send the PUT request with authorization
        Response response = RestAssured.given()
                .baseUri(BaseURL)                          // Base URL of the API
                .basePath(changeRolePath)                  // Endpoint path including user ID
                .header("Content-Type", "application/json")// Specify request body type
                .header("Authorization", "Bearer " + adminToken) // Pass admin token for authorization
                .body(changeRolePayload)                   // Attach payload with new role
                .log().all()                               // Log request details
                .put()                                     // Use PUT method to update role
                .then().extract().response();              // Extract response

        // Print response for debugging
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody().asString());

        // Assert that the role change was successful
        Assert.assertEquals(response.getStatusCode(), 200, "Expected status code 200");
    }

}
