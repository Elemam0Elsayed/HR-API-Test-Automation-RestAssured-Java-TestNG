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

## Author

Elemam Elsayed
