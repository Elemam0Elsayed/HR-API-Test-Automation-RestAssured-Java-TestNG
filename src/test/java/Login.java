import org.testng.Assert;
import org.testng.annotations.Test;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.http.ContentType;
import utils.jsonReader;

import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.lessThan;

@Epic("HR Management API")
@Feature("Login")
public class Login extends BaseTest {

    jsonReader data = new jsonReader("loginData");

    String email = data.getJsonReader("$.validLogin.email");
    String password = data.getJsonReader("$.validLogin.password");
    String invalidEmail = data.getJsonReader("$.invalidLogin.email");
    String invalidPassword = data.getJsonReader("$.invalidLogin.password");
    //===========Valid Login=====================================
    @Test(description = "Verify that Super Admin can login successfully")
    public void loginSuperAdmin() {


        Map<String, String> loginBody = Map.of(
                "email", email,
                "password", password
        );

        String loginToken =
                given()
                        .contentType(ContentType.JSON)
                        .body(loginBody)
                        .when()
                        .post(LOGIN_ENDPOINT)
                        .then()
                        .statusCode(200).time(lessThan(2000L))
                        .extract()
                        .path("token");

        Assert.assertNotNull(loginToken, "Token should not be null after a successful login");


    }

    //===========Invalid Login=====================================
    @Test(description="Verify that user cannot login with invalid credentials")
    public void loginEmptyPassword() {


        Map<String, String> loginBody = Map.of(
                "email", email,
                "password",""
        );


        given()
                .contentType(ContentType.JSON)
                .body(loginBody)
                .when()
                .post(LOGIN_ENDPOINT)
                .then()
                .statusCode(400).time(lessThan(2000L));


    }

    @Test(description="Verify that user cannot login with invalid Email")
    public void loginInvalidEmail() {


        Map<String, String> loginBody = Map.of(
                "email", invalidEmail,
                "password", password
        );


                given()
                        .contentType(ContentType.JSON)
                        .body(loginBody)
                        .when()
                        .post(LOGIN_ENDPOINT)
                        .then()
                        .statusCode(401).time(lessThan(2000L));


    }

    @Test(description="Verify that user cannot login Without Data")
    public void loginWithoutData() {
        String loginBody = """
                {

                }
                """;


                given()
                        .contentType(ContentType.JSON)
                        .body(loginBody)
                        .when()
                        .post(LOGIN_ENDPOINT)
                        .then()
                        .statusCode(400).time(lessThan(2000L));


    }

    @Test(description="Verify that user cannot login with invalid password")
    public void loginInvalidPassword() {

        Map<String, String> loginBody = Map.of(
                "email", email,
                "password", invalidPassword
        );


                given()
                        .contentType(ContentType.JSON)
                        .body(loginBody)
                        .when()
                        .post(LOGIN_ENDPOINT)
                        .then()
                        .statusCode(401).time(lessThan(2000L));

    }

    @Test(description="Verify that user cannot login with invalid malformed data")
    public void loginWithInvalidMalformed() {

        String loginBody = """
                {
                  "email": "super",
                  "password": "super"
                }
                """;


                given()
                        .contentType(ContentType.JSON)
                        .body(loginBody)
                        .when()
                        .post(LOGIN_ENDPOINT)
                        .then()
                        .statusCode(401).time(lessThan(2000L));

    }
}
