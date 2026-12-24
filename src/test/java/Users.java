import io.restassured.http.ContentType;
import org.testng.annotations.Test;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import utils.jsonReader;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.lessThan;

@Epic("HR Management API")
@Feature("User Management")
public class Users extends BaseTest {
    List<String> userIds;

    jsonReader data = new jsonReader("usersData");

    String userEmail = data.getJsonReader("$.validUser.email");
    String invalidUserId = data.getJsonReader("$.invalidUser.id");
    String nonExistingUserId = data.getJsonReader("$.nonExistingUser.id");

    private Map<String, Object> updateRolesBody(String userId) {
        return Map.of(
                "userId", userId,
                "userEmail", userEmail,
                "roles", List.of(
                        Map.of("displayValue", "Admin", "isSelected", false),
                        Map.of("displayValue", "hr", "isSelected", true),
                        Map.of("displayValue", "SuperAdmin", "isSelected", false)
                )
        );
    }

    //========== Valid ======================================================
    @Test(description = "Verify that all users can be retrieved successfully")
    public void getAllUsers() {

        userIds =
                given()
                        .header("Authorization", "Bearer " + getToken())
                        .when()
                        .get(GET_USERS_ENDPOINT)
                        .then()
                        .statusCode(200).time(lessThan(2000L))
                        .extract()
                        .jsonPath()
                        .getList("id");
    }

    @Test(description = "Verify that roles of an existing user can be retrieved", dependsOnMethods = "getAllUsers")
    public void getUserRoles() {

        String userId = userIds.get(3);

        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("userId", userId)
                .when()
                .get(USER_ROLES_ENDPOINT)
                .then()
                .statusCode(200).time(lessThan(2000L));
    }

    @Test(description = "Verify that roles of an existing user can be updated", dependsOnMethods = "getAllUsers")
    public void updateUserRoles() {

        String userId = userIds.get(3);

        given().
                header("Authorization", "Bearer " + getToken())
                .contentType(ContentType.JSON)
                .body(updateRolesBody(userId))
                .when()
                .post(UPDATE_ROLES_ENDPOINT)
                .then()
                .statusCode(201).time(lessThan(2000L));
    }

    @Test(description = "Verify that an existing user can be deleted", dependsOnMethods = "getAllUsers")
    public void deleteUser() {

        String userId = userIds.get(12);

        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("userId", userId)
                .when()
                .delete(DELETE_USER_ENDPOINT)
                .then()
                .statusCode(204)
                .time(lessThan(2000L));
    }

    //===== invalid ==================================================
    @Test(description = "Verify that getting user roles without an ID returns 400")
    public void getUserRolesWithoutID() {

        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("userId", "")
                .when()
                .get(USER_ROLES_ENDPOINT)
                .then()
                .statusCode(400).time(lessThan(2000L));
    }

    @Test(description = "Verify that getting user roles with an invalid ID returns 500")
    public void getUserRolesWithInvalid_ID() {

        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("userId", invalidUserId)
                .when()
                .get(USER_ROLES_ENDPOINT)
                .then()
                .statusCode(500).time(lessThan(2000L));
    }

    @Test(description = "Verify that updating user roles without an ID returns 404")
    public void updateUserRolesWithout_ID() {

        given().
                header("Authorization", "Bearer " + getToken())
                .contentType(ContentType.JSON)
                .body(updateRolesBody(""))
                .when()
                .post(UPDATE_ROLES_ENDPOINT)
                .then()
                .statusCode(404).time(lessThan(2000L));
    }

    @Test(description = "Verify that deleting a non-existing user returns 404")
    public void deleteUserNot_Exist() {

        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("userId", nonExistingUserId)
                .when()
                .delete(DELETE_USER_ENDPOINT)
                .then()
                .statusCode(404)
                .time(lessThan(2000L));
    }

    @Test(description = "Verify that getting roles of an already deleted user returns 500", dependsOnMethods = "getAllUsers")
    public void GetUserAlreadyDelete() {

        String userId = userIds.get(11);

        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("userId", userId)
                .when()
                .delete(DELETE_USER_ENDPOINT)
                .then()
                .statusCode(204)
                .time(lessThan(2000L));

        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("userId", userId)
                .when()
                .get(USER_ROLES_ENDPOINT)
                .then()
                .statusCode(500).time(lessThan(2000L));
    }

    @Test(description = "Verify that deleting an already deleted user returns 404", dependsOnMethods = "getAllUsers")
    public void deleteUserAlreadyDelete() {
        String userId = userIds.get(10);

        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("userId", userId)
                .when()
                .delete(DELETE_USER_ENDPOINT)
                .then()
                .statusCode(204)
                .time(lessThan(2000L));
        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("userId", userId)
                .when()
                .delete(DELETE_USER_ENDPOINT)
                .then()
                .statusCode(404)
                .time(lessThan(2000L));
    }

}
