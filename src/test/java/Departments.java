import org.testng.annotations.Test;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.http.ContentType;
import utils.jsonReader;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;

@Epic("HR Management API")
@Feature("Departments")
public class Departments extends BaseTest {

    jsonReader data = new jsonReader("departmentsData");

    String validDeptName = data.getJsonReader("$.validDepartment.name");
    String invalidDeptName = data.getJsonReader("$.invalidDepartment.name");

    //===========Valid Department=====================================
    @Test(description = "Verify that all departments can be retrieved successfully")
    public void getAllDepartments() {

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .when()
                .get(DEPARTMENT_ENDPOINT)
                .then()
                .statusCode(200)
                .time(lessThan(2000L))
                .body("size()", equalTo(5));
    }


    @Test(description = "Verify that a department can be retrieved by a valid name")
    public void getDepartment_ValidName() {

        given()
                .header("Authorization", "Bearer " + getToken())
                .pathParam("name", validDeptName)
                .when()
                .get(DEPARTMENT_ENDPOINT + "/{name}")
                .then()
                .statusCode(200)
                .body("id", equalTo(5))
                .body("name", equalTo(validDeptName));
    }

    //===========Invalid Department=====================================
    @Test(description = "Verify that retrieving a department with a non-existing name returns 404")
    public void getDepartment_InvalidName() {

        given()
                .header("Authorization", "Bearer " + getToken())
                .pathParam("name", invalidDeptName)
                .when()
                .get(DEPARTMENT_ENDPOINT + "/{name}")
                .then()
                .statusCode(404);
    }

    @Test(description = "Verify that retrieving a department with an empty name returns 400")
    public void getEmptyDepartment() {

        given()
                .header("Authorization", "Bearer " + getToken())
                .pathParam("name", " ")
                .when()
                .get(DEPARTMENT_ENDPOINT + "/{name}")
                .then()
                .statusCode(400);
    }


}
