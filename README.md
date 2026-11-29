# Student Management System

A REST API built with **Java and Spring Boot** to manage students and the courses they take. Data is stored in MySQL, input is validated, and the API is protected with HTTP Basic authentication.

This is my first Java backend project, built as part of a Java lab course.

## Features

- Create, read, update and delete (CRUD) students
- Add courses to a student (one-to-many relationship)
- Search students by exact name, partial name or email
- Pagination and sorting
- Input validation with readable error messages
- Centralised exception handling for validation errors
- HTTP Basic authentication with Spring Security
- Integration tests with JUnit and MockMvc on an in-memory H2 database

## Tech Stack

| Layer      | Technology                          |
|------------|-------------------------------------|
| Language   | Java 17+                            |
| Framework  | Spring Boot 4.1 (Spring Web MVC)    |
| Persistence| Spring Data JPA (Hibernate)         |
| Database   | MySQL 8 (H2 for tests)              |
| Validation | Jakarta Bean Validation             |
| Security   | Spring Security                     |
| Testing    | JUnit, MockMvc                      |
| Build      | Maven                               |

## Architecture

```mermaid
flowchart LR
    C[Client: curl / browser] --> S[Spring Security<br/>HTTP Basic]
    S --> H[HelloController]
    H --> R[Spring Data JPA<br/>repositories]
    R --> D[(MySQL)]
    H -. validation errors .-> E[GlobalExceptionHandler]
```

### Data Model

```mermaid
erDiagram
    STUDENTS ||--o{ COURSE : takes
    STUDENTS {
        int id PK
        string name
        string email
    }
    COURSE {
        int id PK
        string course_name
        int credits
        int student_id FK
    }
```

## Project Structure

```
.
├── pom.xml
├── application-local.properties.example
└── src
    ├── main
    │   ├── java/com/example/ucs067/studentmanagement
    │   │   ├── StudentManagementApplication.java
    │   │   ├── Student.java
    │   │   ├── Course.java
    │   │   ├── config/SecurityConfig.java
    │   │   ├── controller/HelloController.java
    │   │   ├── exception/GlobalExceptionHandler.java
    │   │   └── repository
    │   │       ├── StudentRepository.java
    │   │       └── CourseRepository.java
    │   └── resources/application.properties
    └── test
        ├── java/.../StudentManagementApplicationTests.java
        └── resources/application.properties
```

## Getting Started

### Prerequisites

- JDK 17 or newer
- MySQL 8
- Maven 3.6.3 or newer, or IntelliJ IDEA (includes Maven)

### 1. Clone the repository

```bash
git clone https://github.com/Abhay-sonkar/Student-management-system.git
cd Student-management-system
```

### 2. Create the database

In the MySQL shell:

```sql
CREATE DATABASE studentdb;
```

Hibernate creates the tables on first start.

### 3. Set your database password

Copy `application-local.properties.example` to `application-local.properties` in the project root, then edit it:

```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

This file is ignored by Git. Alternatively, use environment variables:

| Variable       | Default                                   |
|----------------|-------------------------------------------|
| `DB_URL`       | `jdbc:mysql://localhost:3306/studentdb`   |
| `DB_USERNAME`  | `root`                                    |
| `DB_PASSWORD`  | empty                                     |
| `APP_USERNAME` | `admin`                                   |
| `APP_PASSWORD` | `admin123`                                |

### 4. Run the application

```bash
mvn spring-boot:run
```

Or open the folder in IntelliJ IDEA and run `StudentManagementApplication`.

The API starts at `http://localhost:8081`.

## Authentication

Every endpoint except `GET /hello` requires HTTP Basic authentication.

| Username | Password   |
|----------|------------|
| `admin`  | `admin123` |

These are demo credentials for local use. Change them with `APP_USERNAME` and `APP_PASSWORD` before exposing the application anywhere.

## API Reference

### General

| Method | Endpoint   | Description                          | Auth |
|--------|------------|--------------------------------------|------|
| GET    | `/hello`   | Health-style greeting                | No   |
| GET    | `/student` | Sample student (not from database)   | Yes  |

### Students

| Method | Endpoint                                   | Description                      |
|--------|--------------------------------------------|----------------------------------|
| GET    | `/students`                                | List all students                |
| GET    | `/students/{id}`                           | Get one student with courses     |
| POST   | `/students`                                | Create a student                 |
| PUT    | `/students/{id}`                           | Update name and email            |
| DELETE | `/students/{id}`                           | Delete a student and their courses |
| GET    | `/students/page?page=0&size=2`             | Paginated list                   |
| GET    | `/students/sort/name`                      | List sorted by name              |
| GET    | `/students/search/name/{name}`             | Search by exact name             |
| GET    | `/students/search/name/contains/{keyword}` | Search by partial name           |
| GET    | `/students/search/email/{email}`           | Search by email                  |

### Courses

| Method | Endpoint                        | Description               |
|--------|---------------------------------|---------------------------|
| GET    | `/courses`                      | List all courses          |
| POST   | `/students/{studentId}/courses` | Add a course to a student |

### Status Codes

| Code | Meaning                                       |
|------|-----------------------------------------------|
| 200  | Request succeeded (including create)          |
| 400  | Invalid request or validation failure         |
| 401  | Missing or wrong credentials                  |
| 404  | Student not found                             |

## Usage Examples

The commands below use Windows Command Prompt quoting. On macOS or Linux, wrap the JSON in single quotes instead, for example `-d '{"name":"Rahul","email":"rahul@example.com"}'`.

**Create a student**

```bat
curl -i -u admin:admin123 -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"name\":\"Rahul\",\"email\":\"rahul@example.com\"}"
```

The database generates the `id`. Use the returned value in the commands below (assumed to be `1`).

**List students**

```bat
curl -i -u admin:admin123 http://localhost:8081/students
```

**Update a student**

```bat
curl -i -u admin:admin123 -X PUT http://localhost:8081/students/1 -H "Content-Type: application/json" -d "{\"name\":\"Rahul Sharma\",\"email\":\"rahul.sharma@example.com\"}"
```

**Add a course**

```bat
curl -i -u admin:admin123 -X POST http://localhost:8081/students/1/courses -H "Content-Type: application/json" -d "{\"courseName\":\"Enterprise Java\",\"credits\":4}"
```

**Get a student with courses**

```bat
curl -i -u admin:admin123 http://localhost:8081/students/1
```

```json
{
  "id": 1,
  "name": "Rahul Sharma",
  "email": "rahul.sharma@example.com",
  "courses": [
    { "id": 1, "courseName": "Enterprise Java", "credits": 4 }
  ]
}
```

**Validation error**

```bat
curl -i -u admin:admin123 -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"name\":\"\",\"email\":\"not-an-email\"}"
```

Returns `400 Bad Request`:

```json
{
  "name": "Student name is required",
  "email": "Please provide a valid email address"
}
```

**Delete a student**

```bat
curl -i -u admin:admin123 -X DELETE http://localhost:8081/students/1
```

## Running Tests

```bash
mvn test
```

Tests use an in-memory H2 database, so MySQL does not need to be running. They cover public and protected access, wrong credentials, validation, the student CRUD flow, protection against overwriting by `id`, and the student–course link.

## Lab Experiment Mapping

| Experiment | Topic                                              |
|------------|----------------------------------------------------|
| 3          | CRUD REST API (in-memory list)                     |
| 4          | MySQL integration with Spring Data JPA             |
| 5          | Derived query methods, pagination and sorting      |
| 6          | One-to-many relationship between Student and Course|
| 7          | Validation and centralised exception handling      |
| 8          | API testing with cURL, JUnit and MockMvc           |
| 9          | Basic authentication with Spring Security          |

The repository holds the final state of the code after Experiment 9.

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `Access denied for user 'root'` | Check the password in `application-local.properties`. Run the app from the project root so the file is found. |
| `Unknown database 'studentdb'` | Run `CREATE DATABASE studentdb;` |
| `Port 8081 was already in use` | Stop the other instance or change `server.port`. |
| `Field 'id' doesn't have a default value` | The `students` table comes from an older version without auto-increment. For practice data only, recreate the database: `DROP DATABASE studentdb; CREATE DATABASE studentdb;` (this deletes all data). |

## Known Limitations and Next Steps

- Course input is not validated yet
- No endpoints to update or delete a single course
- Email addresses are not enforced as unique
- Entities are used directly in requests and responses; DTOs and a service layer would separate concerns
- An unknown sort field on `/students/page` returns a server error
- A single in-memory user with no roles

## Author

**Abhay Kumar Sonkar** · [GitHub](https://github.com/Abhay-sonkar)
