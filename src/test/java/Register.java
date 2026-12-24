import org.testng.annotations.Test;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.http.ContentType;
import utils.jsonReader;

import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.lessThan;

@Epic("HR Management API")
@Feature("Register")
public class Register extends BaseTest {

    jsonReader data = new jsonReader("registerData");

    String fullName = data.getJsonReader("$.validRegister.fullName");
    String password = data.getJsonReader("$.validRegister.password");
    String confirmPassword = data.getJsonReader("$.validRegister.confirmPassword");
    String adminRole = data.getJsonReader("$.validRegister.roleName");

    String superAdminRole = data.getJsonReader("$.superAdminRegister.roleName");

    String invalidFullName = data.getJsonReader("$.invalidRegister.fullName");
    String invalidPassword = data.getJsonReader("$.invalidRegister.password");
    String invalidConfirmPassword = data.getJsonReader("$.invalidRegister.confirmPassword");
    String wrongConfirmPassword = data.getJsonReader("$.invalidRegister.wrongConfirmPassword");
    String invalidRole = data.getJsonReader("$.invalidRegister.roleName");

    String unique = String.valueOf(System.currentTimeMillis());
    String adminEmail = "emam" + unique + "@example.com";
    String superAdminEmail = "emam" + unique + "sa@example.com";
    String invalidEmail = "emam" + unique + "invalid@example.com";

    //===========Valid register=====================================
    @Test(description = "Verify that an admin can be registered successfully", priority = 1)
    public void registerAdmin() {

        Map<String, String> registerBody = Map.of(
                "fullName", fullName,
                "email", adminEmail,
                "password", password,
                "confirmPassword", confirmPassword,
                "roleName", adminRole
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(registerBody)
                .when()
                .post(REGISTER_ENDPOINT)
                .then()
                .statusCode(204).time(lessThan(2000L));
    }

    @Test(description = "Verify that a super admin can be registered successfully")
    public void registerSuperAdmin() {

        Map<String, String> registerBody = Map.of(
                "fullName", fullName,
                "email", superAdminEmail,
                "password", password,
                "confirmPassword", confirmPassword,
                "roleName", superAdminRole
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(registerBody)
                .when()
                .post(REGISTER_ENDPOINT)
                .then()
                .statusCode(204).time(lessThan(2000L));
    }

    //===========Invalid register=====================================
    @Test(description = "Verify that registering with a duplicate email returns 400", priority = 2)
    public void RegisterAdminDuplicateEmail() {

        Map<String, String> registerBody = Map.of(
                "fullName", fullName,
                "email", adminEmail,
                "password", password,
                "confirmPassword", confirmPassword,
                "roleName", adminRole
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(registerBody)
                .when()
                .post(REGISTER_ENDPOINT)
                .then()
                .statusCode(400).time(lessThan(2000L));
    }

    @Test(description = "Verify that registering with an empty password returns 400")
    public void RegisterAdminEmptyPassword() {

        Map<String, String> registerBody = Map.of(
                "fullName", fullName,
                "email", invalidEmail,
                "password", "",
                "confirmPassword", "",
                "roleName", superAdminRole
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(registerBody)
                .when()
                .post(REGISTER_ENDPOINT)
                .then()
                .statusCode(400).time(lessThan(2000L));
    }

    @Test(description = "Verify that registering with an empty full name returns 400")
    public void RegisterAdminEmptyfullName() {

        Map<String, String> registerBody = Map.of(
                "fullName", "",
                "email", invalidEmail,
                "password", invalidPassword,
                "confirmPassword", invalidConfirmPassword,
                "roleName", superAdminRole
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(registerBody)
                .when()
                .post(REGISTER_ENDPOINT)
                .then()
                .statusCode(400).time(lessThan(2000L));
    }

    @Test(description = "Verify that registering with an empty email returns 400")
    public void RegisterAdminEmptyEmail() {

        Map<String, String> registerBody = Map.of(
                "fullName", invalidFullName,
                "email", "",
                "password", invalidPassword,
                "confirmPassword", invalidConfirmPassword,
                "roleName", superAdminRole
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(registerBody)
                .when()
                .post(REGISTER_ENDPOINT)
                .then()
                .statusCode(400).time(lessThan(2000L));
    }

    @Test(description = "Verify that registering with a password different from the confirm password returns 400")
    public void RegisterPassword_is_different_from_confirmPassword() {

        Map<String, String> registerBody = Map.of(
                "fullName", invalidFullName,
                "email", invalidEmail,
                "password", invalidPassword,
                "confirmPassword", wrongConfirmPassword,
                "roleName", superAdminRole
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(registerBody)
                .when()
                .post(REGISTER_ENDPOINT)
                .then()
                .statusCode(400).time(lessThan(2000L));
    }

    @Test(description = "Verify that registering with an empty role name returns 404")
    public void RegisterEmptyRoleName() {

        Map<String, String> registerBody = Map.of(
                "fullName", invalidFullName,
                "email", invalidEmail,
                "password", invalidPassword,
                "confirmPassword", invalidConfirmPassword,
                "roleName", ""
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(registerBody)
                .when()
                .post(REGISTER_ENDPOINT)
                .then()
                .statusCode(404).time(lessThan(2000L));
    }
}
