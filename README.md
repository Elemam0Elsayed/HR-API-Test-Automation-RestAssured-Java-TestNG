# HR System API Testing

API test automation for a mock HR management system, built with **REST Assured**, **Java**, and **TestNG**.

## Tech Stack

| Tool | Version |
|------|---------|
| Java | 25 |
| REST Assured | 5.5.6 |
| TestNG | 7.11.0 |
| Hamcrest | 3.0 |
| Jackson Databind | 2.17.2 |
| Allure | 2.29.1 |
| Maven | Build and dependency management |

## Test Coverage

76 test cases and 10 reported bugs across these modules:

- Login
- Register
- Attendance
- Employee
- Department
- Users

Tests validate RESTful endpoints for authentication and CRUD operations, verifying response codes, payload structure, and data integrity.

## Project Structure

```
Api_Prj/
├── pom.xml
├── testng.xml
├── src/
│   ├── main/java/utils/
│   │   └── jsonReader.java
│   └── test/java/
│       ├── BaseTest.java
│       ├── Login.java
│       ├── Register.java
│       ├── Attendence.java
│       ├── Employee.java
│       ├── Departments.java
│       ├── Users.java
│       └── testdata/
│           ├── loginData.json
│           ├── registerData.json
│           ├── departmentsData.json
│           ├── usersData.json
│           ├── employeeData.json
│           └── attendanceData.json
```

## Design

- **BaseTest** — logs in once per suite (`@BeforeTest`) and exposes the auth token through `getToken()`; all endpoint URLs are constants in one place.
- **Test data is separated from test logic** — each class reads its data from its own JSON file in `testdata/`, and every test builds its own request body as a `Map`.
- **Every test has a description** (`@Test(description = ...)`) and is grouped in the Allure report by feature (`@Epic` / `@Feature`).
- **TestNG suite** — `testng.xml` runs all six classes in order: Login, Register, Departments, Users, Employee, Attendence.

## How to Run

Run the full suite:

```
mvn test
```

Or run `testng.xml` from IntelliJ (right-click → Run).

## Allure Report

After the run, generate the report with:

```
mvn allure:serve
```

The report opens in the browser. To generate the static report only:

```
mvn allure:report
```

## Notes

The tests run against a mock HR service used for learning and portfolio purposes. The test data files in `src/test/java/testdata/` are not committed to this repo (see `.gitignore`) — they contain the test account details for that mock service. To run the tests, create the data files locally in `testdata/` (`loginData`, `registerData`, `departmentsData`, `usersData`, `employeeData`, `attendanceData`) with the structure each test class expects.

## Author

Elemam Elsayed
