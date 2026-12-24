import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeTest;
import utils.jsonReader;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.lessThan;

public class BaseTest {

    protected static final String BASE_URI = "http://hr-123.runasp.net";
    protected static final String LOGIN_ENDPOINT = "/api/ApplicationUser/login";
    protected static final String REGISTER_ENDPOINT = "/api/ApplicationUser/register";
    protected static final String DEPARTMENT_ENDPOINT = "/api/Department";
    protected static final String GET_USERS_ENDPOINT = "/api/SuperAdmin/GetUsers";
    protected static final String USER_ROLES_ENDPOINT = "/api/SuperAdmin/UserRoles";
    protected static final String UPDATE_ROLES_ENDPOINT = "/api/SuperAdmin/UpdateRoles";
    protected static final String DELETE_USER_ENDPOINT = "/api/SuperAdmin/DeleteUser";
    protected static final String EMPLOYEE_ENDPOINT = "/api/Employee";
    protected static final String ATTENDANCE_ENDPOINT = "/api/Attendence";

    private static String token;

    @BeforeTest
    public void login() {
        getToken();
    }

    protected static String getToken() {
        if (token == null) {
            RestAssured.baseURI = BASE_URI;

            jsonReader data = new jsonReader("loginData");
            String email = data.getJsonReader("$.validLogin.email");
            String password = data.getJsonReader("$.validLogin.password");

            token = given()
                    .contentType(ContentType.JSON)
                    .body(Map.of("email", email, "password", password))
                    .when()
                    .post(LOGIN_ENDPOINT)
                    .then()
                    .statusCode(200).time(lessThan(2000L))
                    .extract()
                    .path("token");
        }
        return token;
    }
}
