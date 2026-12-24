import io.restassured.http.ContentType;
import org.testng.annotations.Test;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import utils.jsonReader;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@Epic("HR Management API")
@Feature("Employee Management")
public class Employee extends BaseTest {
    static int employee1_Id;
    static int employee2_Id;
    static int selectedId;
    static int selectedId2;
    List<Integer> employeeIds;

    jsonReader data = new jsonReader("employeeData");

    long validSsn = Long.parseLong(data.getJsonReader("$.validEmployee.ssn"));
    String validFullName = data.getJsonReader("$.validEmployee.fullName");
    String address = data.getJsonReader("$.validEmployee.address");
    String phoneNumber = data.getJsonReader("$.validEmployee.phoneNumber");
    int validGender = Integer.parseInt(data.getJsonReader("$.validEmployee.gender"));
    String nationality = data.getJsonReader("$.validEmployee.nationality");
    String birthDate = data.getJsonReader("$.validEmployee.birthDate");
    String contractDate = data.getJsonReader("$.validEmployee.contractDate");
    int baseSalary = Integer.parseInt(data.getJsonReader("$.validEmployee.baseSalary"));
    String arrival = data.getJsonReader("$.validEmployee.arrival");
    String departure = data.getJsonReader("$.validEmployee.departure");
    String departmentName = data.getJsonReader("$.validEmployee.departmentName");

    long secondSsn = Long.parseLong(data.getJsonReader("$.secondEmployee.ssn"));
    String secondFullName = data.getJsonReader("$.secondEmployee.fullName");
    int secondGender = Integer.parseInt(data.getJsonReader("$.secondEmployee.gender"));

    long updatedSsn = Long.parseLong(data.getJsonReader("$.updatedEmployee.ssn"));
    String updatedFullName = data.getJsonReader("$.updatedEmployee.fullName");
    int updatedGender = Integer.parseInt(data.getJsonReader("$.updatedEmployee.gender"));

    String invalidFullName = data.getJsonReader("$.invalidEmployee.fullName");
    String invalidDepartment = data.getJsonReader("$.invalidEmployee.nonExistingDepartment");
    String futureBirthDate = data.getJsonReader("$.invalidEmployee.futureBirthDate");
    int negativeSalary = Integer.parseInt(data.getJsonReader("$.invalidEmployee.negativeSalary"));

    private Map<String, Object> employeeBody(long ssn, String fullName, int gender) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ssn", ssn);
        body.put("fullName", fullName);
        body.put("address", address);
        body.put("phoneNumber", phoneNumber);
        body.put("gender", gender);
        body.put("nationality", nationality);
        body.put("birthDate", birthDate);
        body.put("contractDate", contractDate);
        body.put("baseSalary", baseSalary);
        body.put("arrival", arrival);
        body.put("departure", departure);
        body.put("departmentName", departmentName);
        return body;
    }

    private Map<String, Object> validEmployeeBody() {
        return employeeBody(validSsn, validFullName, validGender);
    }

    private Map<String, Object> secondEmployeeBody() {
        return employeeBody(secondSsn, secondFullName, secondGender);
    }

    private Map<String, Object> updatedEmployeeBody() {
        return employeeBody(updatedSsn, updatedFullName, updatedGender);
    }

    //======== Valid====================================================
    @Test(description = "Verify that all employees can be retrieved successfully")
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
         selectedId = employeeIds.get(2);
        selectedId2 = employeeIds.get(3);
    }


    @Test(description = "Verify that a new employee can be added successfully")
    public void addEmployee() {

        employee1_Id = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(validEmployeeBody())
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getInt("id");

    }

    @Test(description = "Verify that a second employee can be added successfully")
    public void addEmployee2() {

        employee2_Id = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(secondEmployeeBody())
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(201)
                .time(lessThan(3000L))
                .extract()
                .jsonPath()
                .getInt("id");
    }

    @Test(description = "Verify that the second added employee can be retrieved by ID", dependsOnMethods = "addEmployee2")
    public void getEmployee2ById() {

        given()
                .header("Authorization", "Bearer " + getToken())
                .when()
                .get(EMPLOYEE_ENDPOINT + "/" + employee2_Id)
                .then()
                .statusCode(200)
                .body("id", equalTo(employee2_Id));
    }

    @Test(description = "Verify that an employee can be retrieved by ID", dependsOnMethods = "getAllEmployees")
    public void getEmployeeById() {

        given()
                .header("Authorization", "Bearer " + getToken())
                .when()
                .get(EMPLOYEE_ENDPOINT + "/" + selectedId)
                .then()
                .statusCode(200)
                .body(notNullValue())
                .body("id", notNullValue())
                .body("fullName", notNullValue())
                .body("departmentName", notNullValue())
                .body("id", equalTo(selectedId));
    }

    @Test(description = "Verify that an employee can be updated successfully", dependsOnMethods = "getAllEmployees")
    public void updateEmployee() {

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(updatedEmployeeBody())
                .when()
                .put(EMPLOYEE_ENDPOINT + "/" + employeeIds.get(3))
                .then()
                .statusCode(200);
    }

    @Test(description = "Verify that an employee can be deleted successfully", dependsOnMethods = "getAllEmployees")
    public void deleteEmployee() {
        int employee_Id = employeeIds.get(5);
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .when()
                .delete(EMPLOYEE_ENDPOINT + "/" + employee_Id)
                .then()
                .statusCode(204);

    }

    @Test(description = "Verify that a deleted employee cannot be retrieved", dependsOnMethods = "getAllEmployees")
    public void getEmployeeBy_Id_afterDelete() {
        int deletedId = employeeIds.get(6);
        // DELETE Employee
        given()
                .header("Authorization", "Bearer " + getToken())
                .when()
                .delete(EMPLOYEE_ENDPOINT + "/" + deletedId)
                .then()
                .statusCode(200);

        // GET After Delete
        given()
                .header("Authorization", "Bearer " + getToken())
                .when()
                .get(EMPLOYEE_ENDPOINT + "/" + deletedId)
                .then()
                .statusCode(404);
    }

    //========= Invalid =================================================================
    @Test(description = "Verify that adding an employee without data returns 400")
    public void addEmployeeWithoutData() {

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(Map.of())
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that adding an employee without SSN returns 400")
    public void addEmployeeWithout_ssn() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("fullName", invalidFullName);
        employeeBody.remove("ssn");

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }


    @Test(description = "Verify that adding an employee with a non-numeric SSN returns 400")
    public void addEmployeeWith_ssnIs_Char() {

        // Raw string on purpose: the SSN value is malformed JSON, a Map always produces valid JSON
        String employeeBody = """
        {
        "ssn": edf,
          "fullName": "Elemam",
          "address": "Mansoura",
          "phoneNumber": "010222222",
          "gender": 1,
          "nationality": "Egyptian",
          "birthDate": "2021-05-23",
          "contractDate": "2026-05-23",
          "baseSalary": 10000,
          "arrival": "09:20:00",
          "departure": "17:20:00",
          "departmentName": "العمليات والإنتاج"
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that adding an employee without full name returns 400")
    public void addEmployeeWithoutFullName() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("ssn", 1234L);
        employeeBody.remove("fullName");

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that adding an employee with a numeric full name returns 400")
    public void addEmployeeWith_FullNameIs_Number() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("ssn", 123L);
        employeeBody.put("fullName", 123);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that adding an employee without gender returns 400")
    public void addEmployeeWithoutGender() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("ssn", 131L);
        employeeBody.put("fullName", invalidFullName);
        employeeBody.remove("gender");

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that adding an employee with a non-numeric gender returns 400")
    public void addEmployeeWith_GenderIs_Char() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("ssn", 12344L);
        employeeBody.put("fullName", invalidFullName);
        employeeBody.put("gender", "M");

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that adding an employee without nationality returns 400")
    public void addEmployeeWithoutNationality() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("ssn", 24131523L);
        employeeBody.put("fullName", invalidFullName);
        employeeBody.remove("nationality");

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that adding an employee with a numeric nationality returns 400")
    public void addEmployeeWith_NationalityIs_Number() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("ssn", 12343434L);
        employeeBody.put("fullName", invalidFullName);
        employeeBody.put("nationality", 33);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that adding an employee without a department returns 400")
    public void addEmployeeWithoutDepartment() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("ssn", 345467L);
        employeeBody.put("fullName", invalidFullName);
        employeeBody.remove("departmentName");

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that adding an employee with a non-existing department returns 404")
    public void addEmployeeWith_DepartmentName_NotExist() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("ssn", 7643545L);
        employeeBody.put("fullName", invalidFullName);
        employeeBody.put("departmentName", invalidDepartment);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(404);

    }

    @Test(description = "Verify that adding an employee with a negative salary returns 400")
    public void addEmployeeWith_NegativeSalary() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("ssn", 7643545L);
        employeeBody.put("fullName", invalidFullName);
        employeeBody.put("gender", 0);
        employeeBody.put("baseSalary", negativeSalary);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that adding an employee with a future birth date returns 400")
    public void addEmployeeWith_futureBirthDate() {

        Map<String, Object> employeeBody = validEmployeeBody();
        employeeBody.put("ssn", 76343545L);
        employeeBody.put("fullName", invalidFullName);
        employeeBody.put("gender", 0);
        employeeBody.put("birthDate", futureBirthDate);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .post(EMPLOYEE_ENDPOINT)
                .then()
                .statusCode(400);

    }


    @Test(description = "Verify that updating an employee without data returns 400", dependsOnMethods = "getAllEmployees")
    public void updateEmployeeWithoutData() {

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(Map.of())
                .when()
                .put(EMPLOYEE_ENDPOINT + "/" + employeeIds.get(4))
                .then()
                .statusCode(400);
    }

    @Test(description = "Verify that updating a non-existing employee returns 400", dependsOnMethods = "getAllEmployees")
    public void updateEmployeeWith_non_existingID() {

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(updatedEmployeeBody())
                .when()
                .put(EMPLOYEE_ENDPOINT + "/9993233329")
                .then()
                .statusCode(400);
    }


    @Test(description = "Verify that updating an employee with an invalid ID format returns 400", dependsOnMethods = "getAllEmployees")
    public void updateEmployeeWith_Invalid_ID_format() {

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(updatedEmployeeBody())
                .when()
                .put(EMPLOYEE_ENDPOINT + "/33e33ee")
                .then()
                .statusCode(400);
    }


    @Test(description = "Verify that updating an employee with a non-existing department returns 404", dependsOnMethods = "getAllEmployees")
    public void updateEmployeeWithInvalid_Department() {

        Map<String, Object> employeeBody = updatedEmployeeBody();
        employeeBody.put("departmentName", invalidDepartment);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .put(EMPLOYEE_ENDPOINT + "/" + employeeIds.get(4))
                .then()
                .statusCode(404);
    }


    @Test(description = "Verify that updating an employee with a negative salary returns 400", dependsOnMethods = "getAllEmployees")
    public void updateEmployeeWith_NegativeSalary() {

        Map<String, Object> employeeBody = updatedEmployeeBody();
        employeeBody.put("baseSalary", negativeSalary);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .put(EMPLOYEE_ENDPOINT + "/" + employeeIds.get(4))
                .then()
                .statusCode(400);
    }


    @Test(description = "Verify that updating an employee with a future birth date returns 400", dependsOnMethods = "getAllEmployees")
    public void updateEmployeeWith_future_birth_date() {

        Map<String, Object> employeeBody = updatedEmployeeBody();
        employeeBody.put("birthDate", futureBirthDate);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .body(employeeBody)
                .when()
                .put(EMPLOYEE_ENDPOINT + "/" + employeeIds.get(4))
                .then()
                .statusCode(400);
    }

    @Test(description = "Verify that deleting a non-existing employee returns 404")
    public void deleteEmployeeWith_non_existing_id() {

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .when()
                .delete(EMPLOYEE_ENDPOINT + "/97005055")
                .then()
                .statusCode(404);

    }

    @Test(description = "Verify that deleting an employee with a negative ID returns 404")
    public void deleteEmployee_Negative_id() {

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .when()
                .delete(EMPLOYEE_ENDPOINT + "/-343435")
                .then()
                .statusCode(404);

    }

    @Test(description = "Verify that deleting an employee with an invalid ID format returns 400")
    public void deleteEmployee_invalidFormat() {

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + getToken())
                .when()
                .delete(EMPLOYEE_ENDPOINT + "/33erwar3")
                .then()
                .statusCode(400);

    }

    @Test(description = "Verify that deleting an employee without authorization returns 401")
    public void deleteEmployeewithout_Authorization_token() {

        given()
                .contentType(ContentType.JSON)
                .when()
                .delete(EMPLOYEE_ENDPOINT + "/2")
                .then()
                .statusCode(401);

    }
}
