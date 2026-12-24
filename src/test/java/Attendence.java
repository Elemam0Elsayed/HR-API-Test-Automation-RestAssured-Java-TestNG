import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import utils.jsonReader;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.Matchers.notNullValue;

@Epic("HR Management API")
@Feature("Attendance")
public class Attendence extends BaseTest {
    List<Integer> attendanceIds;
    List<Integer> employeeIds;
    int empId;

    jsonReader data = new jsonReader("attendanceData");

    String day = data.getJsonReader("$.validAttendance.day");
    String arrival = data.getJsonReader("$.validAttendance.arrival");
    String departure = data.getJsonReader("$.validAttendance.departure");
    String deptName = data.getJsonReader("$.validAttendance.deptName");
    String empName = data.getJsonReader("$.validAttendance.empName");

    private Map<String, Object> attendanceBody(int empId, int status) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("empId", empId);
        body.put("day", day);
        body.put("arrival", arrival);
        body.put("departure", departure);
        body.put("status", status);
        body.put("deptName", deptName);
        body.put("empName", empName);
        return body;
    }



    public void getAllEmployees() {
        employeeIds =
                given()
                        .header("Authorization", "Bearer " + getToken())
                        .when()
                        .get(EMPLOYEE_ENDPOINT)
                        .then()
                        .statusCode(200)
                        .body("size()", greaterThan(0))
                        .body("id", everyItem(notNullValue()))
                        .body("fullName", everyItem(notNullValue()))
                        .body("departmentName", everyItem(notNullValue()))
                        .extract()
                        .jsonPath()
                        .getList("id");
    }

    @BeforeClass
    public void setup() {
        getAllEmployees();
    }

    //=======Valid =================================================================

    @Test(description = "Verify that an absent attendance record can be created")
    public void CreateAttendanceAbsent() {

         empId = employeeIds.get(4);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(attendanceBody(empId, 1))
                .when()
                .post(ATTENDANCE_ENDPOINT)
                .then()
                .statusCode(201);
    }

    @Test(description = "Verify that all attendance records can be retrieved successfully")
    public void getAttendanceIds() {

        attendanceIds =
                given()
                        .contentType(ContentType.JSON)
                        .header("Authorization", "Bearer " + getToken())
                        .when()
                        .get(ATTENDANCE_ENDPOINT)
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getList("empId");
    }


    @Test(description = "Verify that an attended attendance record can be created")
    public void CreateAttendanceAttended() {

        int empId2 = employeeIds.get(7);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(attendanceBody(empId2, 0))
                .when()
                .post(ATTENDANCE_ENDPOINT)
                .then()
                .statusCode(201);
    }

    @Test(description = "Verify that attendance can be retrieved by employee ID")
    public void getAttendanceByEmpId() {

        given()
                .header("Authorization", "Bearer " + getToken())
                .when()
                .get(ATTENDANCE_ENDPOINT + "/" + empId)
                .then()
                .statusCode(200)
                .body("empId", hasItem(empId))
                .body("empName", notNullValue())
                .body("deptName", notNullValue());
    }

    @Test(description = "Verify that an attendance record can be deleted")
    public void deleteAttendance() {

        int empId2 = employeeIds.get(7);
        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("date", day)
                .when()
                .delete(ATTENDANCE_ENDPOINT + "/" + empId2)
                .then()
                .statusCode(204);
    }

//============== invalid=========================
    @Test(description = "Verify that a deleted attendance record returns 404")
    public void getAttendance_Delete() {
        int empId2 = employeeIds.get(7);

        given()
                .header("Authorization", "Bearer " + getToken())
                .when()
                .get(ATTENDANCE_ENDPOINT + "/" + empId2)
                .then()
                .statusCode(404);
    }

    @Test(description = "Verify that creating attendance with an invalid status returns 400")
    public void CreateAttendanceWithInvalidStatus_value() {

        int empId3 = employeeIds.get(6);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(attendanceBody(empId3, -43))
                .when()
                .post(ATTENDANCE_ENDPOINT)
                .then()
                .statusCode(400);
    }


    @Test(description = "Verify that creating attendance without data returns 400")
    public void CreateAttendanceWithoutData() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .when()
                .post(ATTENDANCE_ENDPOINT)
                .then()
                .statusCode(400);
    }

    @Test(description = "Verify that creating attendance with an invalid employee ID returns 400")
    public void CreateAttendanceWithInvalid_ID() {

        // Raw string on purpose: the employee ID value is malformed JSON, a Map always produces valid JSON
        String body = """
                {
                  "empId": 32we,
                  "day": "2026-05-25",
                  "arrival": "09:00:00",
                  "departure": "17:00:00",
                  "status": 1,
                  "deptName": "العمليات والإنتاج",
                  "empName": "Elemam"
                } """;

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(body)
                .when()
                .post(ATTENDANCE_ENDPOINT)
                .then()
                .statusCode(400);
    }

    @Test(description = "Verify that creating attendance without an employee ID returns 400")
    public void CreateAttendanceWithout_ID() {

        // Raw string on purpose: the employee ID value is malformed JSON, a Map always produces valid JSON
        String body = """
                {
                  "empId":,
                  "day": "2026-05-25",
                  "arrival": "09:00:00",
                  "departure": "17:00:00",
                  "status": 1,
                  "deptName": "العمليات والإنتاج",
                  "empName": "Elemam"
                } """;

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(body)
                .when()
                .post(ATTENDANCE_ENDPOINT)
                .then()
                .statusCode(400);
    }

    @Test(description = "Verify that creating attendance without a day returns 400")
    public void CreateAttendanceWithoutDay() {

        int empId = employeeIds.get(4);

        // Raw string on purpose: the day value is malformed JSON, a Map always produces valid JSON
        String body = String.format("""
                {
                  "empId": %d,
                  "arrival": "09:00:00",
                  "departure": "17:00:00",
                  "day": ,
                  "status": 1,
                  "deptName": "العمليات والإنتاج",
                  "empName": "Elemam"
                }
                """, empId);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(body)
                .when()
                .post(ATTENDANCE_ENDPOINT)
                .then()
                .statusCode(400);
    }

    @Test(description = "Verify that creating attendance with a numeric employee name returns 400")
    public void CreateAttendanceWithNumberIn_EmpName() {

        int empId = employeeIds.get(4);

        Map<String, Object> body = attendanceBody(empId, 1);
        body.put("empName", 123);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(body)
                .when()
                .post(ATTENDANCE_ENDPOINT)
                .then()
                .statusCode(400);
    }

    @Test(description = "Verify that creating attendance without a department returns 400")
    public void CreateAttendanceWithout_Departure() {

        int empId = employeeIds.get(4);

        // Raw string on purpose: the department value is malformed JSON, a Map always produces valid JSON
        String body = String.format("""
                {
                  "empId": %d,
                  "day": "2026-05-25",
                  "arrival": "09:00:00",
                  "departure": "17:00:00",
                  "status": 1,
                  "deptName": ,
                  "empName": "Elemam"
                }
                """, empId);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(body)
                .when()
                .post(ATTENDANCE_ENDPOINT)
                .then()
                .statusCode(400);
    }

    @Test(description = "Verify that creating attendance without authorization returns 401")
    public void CreateAttendanceWithout_token() {

        int empId = employeeIds.get(4);

        Map<String, Object> body = attendanceBody(empId, 1);
        body.put("empName", 123);

        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post(ATTENDANCE_ENDPOINT)
                .then()
                .statusCode(401);
    }

    @Test(description = "Verify that deleting attendance with an invalid ID returns 400")
    public void deleteAttendanceWithInvalid_ID() {

        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("date", day)
                .when()
                .delete(ATTENDANCE_ENDPOINT + "/232EFWE")
                .then()
                .statusCode(400);
    }

    @Test(description = "Verify that deleting attendance without authorization returns 401")
    public void deleteAttendanceWithoutAuthorization() {

        int empId = employeeIds.get(2);

        given()
                .queryParam("date", day)
                .when()
                .delete(ATTENDANCE_ENDPOINT + "/" + empId)
                .then()
                .statusCode(401);
    }

    @Test(description = "Verify that deleting an already deleted attendance record returns 404")
    public void deleteAttendanceAlready_Delete() {

        int empId = employeeIds.get(1);

        given()
                .header("Authorization", "Bearer " + getToken())
                .queryParam("date", day)
                .when()
                .delete(ATTENDANCE_ENDPOINT + "/" + empId)
                .then()
                .statusCode(404);
    }
}
