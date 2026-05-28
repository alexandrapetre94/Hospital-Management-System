# Programming 5 - Hospital Management System

## Student Information

| Field         | Value                              |
|---------------|------------------------------------|
| Name          | Alexandra Petre                    |
| Email         | alexandra.petre@student.kdg.be     |
| Academic Year | 2025-2026                          |
| Group         | ACS202                             |

---

## Domain Entities

### Patient
Represents a patient in the hospital. Uses single-table inheritance with a discriminator column `patient_type`.

| Field           | Type        | Description                                      |
|-----------------|-------------|--------------------------------------------------|
| id              | Integer     | Primary key, auto-generated                      |
| name            | String      | Full name of the patient (required)              |
| age             | int         | Age of the patient                               |
| bloodType       | BloodType   | Enum: blood type (e.g. A_POSITIVE, O_NEGATIVE)   |
| insured         | boolean     | Whether the patient has insurance                |
| insuranceNumber | String      | Optional insurance number                        |
| imageUrl        | String      | Optional profile image                           |
| familyDoctor    | Doctor      | Optional ManyToOne relationship to a Doctor      |
| doctors         | List\<Doctor\> | Doctors linked via consultations (OneToMany)  |
| appointments    | List\<Appointment\> | Appointments linked to the patient       |

---

### Doctor
Represents a doctor working in the hospital.

| Field          | Type           | Description                                      |
|----------------|----------------|--------------------------------------------------|
| id             | Integer        | Primary key, auto-generated                      |
| name           | String         | Full name of the doctor (required)               |
| specialization | Specialization | Enum: medical specialization                     |
| experience     | int            | Years of experience                              |
| rating         | double         | Doctor rating                                    |
| available      | boolean        | Whether the doctor is currently available        |
| imageUrl       | String         | Optional profile image                           |
| patient        | Patient        | ManyToOne: the patient this doctor is linked to  |
| appointments   | List\<Appointment\> | Appointments involving this doctor          |

---

### Consultation
Join entity between `Patient` and `Doctor`. Implements the refactored many-to-many relationship.

| Field            | Type          | Description                              |
|------------------|---------------|------------------------------------------|
| id               | Integer       | Primary key, auto-generated              |
| patient          | Patient       | ManyToOne (lazy)                         |
| doctor           | Doctor        | ManyToOne (lazy)                         |
| consultationDate | LocalDateTime | Date and time of the consultation        |

---

### Appointment
Represents a medical appointment between a patient and a doctor.

| Field     | Type      | Description                              |
|-----------|-----------|------------------------------------------|
| id        | Integer   | Primary key, auto-generated              |
| date      | LocalDate | Date of the appointment                  |
| cost      | double    | Cost of the appointment                  |
| doctorId  | Integer   | Foreign key to Doctor                    |
| patientId | Integer   | Foreign key to Patient                   |
| doctor    | Doctor    | ManyToOne (lazy, read-only)              |
| patient   | Patient   | ManyToOne (lazy, read-only)              |

---

### Entity Relationships

- `Patient` - `Doctor` : Many-to-Many via `Consultation`
- `Patient` - `Doctor` : ManyToOne (optional family doctor)
- `Appointment` - `Doctor` : ManyToOne
- `Appointment` - `Patient` : ManyToOne
- `Doctor` - `Patient` : ManyToOne

---

## How to Build and Run

### Requirements

- Java 21
- Docker and Docker Compose

### 1. Start the database

From the root of the project, run:

```bash
docker-compose up -d 
```

### 2. Buid the project
```bash
./gradlew build
```

### 3. Run the application
```bash
./gradlew bootRun
```
**Or run the built JAR directly:**
```bash
java -jar build/libs/project5-0.0.1-SNAPSHOT.jar
```
The application will be available at http://localhost:8080.


### 4. Stop the database
```bash
docker-compose down
```

---
# Week 2

### Fetching one patient - OK

```http
GET http://localhost:8080/api/patient/1
Accept: application/json
```
```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": 1,
  "name": "Rachel Green",
  "age": 0,
  "bloodType": null,
  "imageUrl": null,
  "insured": false,
  "insuranceNumber": null,
  "patientTypeDisplay": "NOT INSURED"
}
```
### Fetching one patient - Not Found
```http
GET http://localhost:8080/api/patient/99999
Accept: application/json
```
```http
HTTP/1.1 404 Not Found
Content-Length: 0
```

### Searching patients by name - OK
```http
GET http://localhost:8080/api/patient/search?name=Bing
Accept: application/json
```
```http
HTTP/1.1 200 OK
Content-Type: application/json

[
{
"id": 4,
"name": "Chandler Bing",
"age": 0,
"bloodType": null,
"imageUrl": null,
"insured": false,
"insuranceNumber": null,
"patientTypeDisplay": "NOT INSURED"
}
]
```

### Deleting a patient - No Content
```http
DELETE http://localhost:8080/api/patient/3
Accept: application/json
```
```http 
HTTP/1.1 204 No Content
Content-Length: 0
```
### Deleting a patient - Not Found
```http 
DELETE http://localhost:8080/api/patient/99999
Accept: application/json
```
```http 
HTTP/1.1 404 Not Found
Content-Length: 0
```

---
# Week 3

### Getting a patient – Not Found (404)

**Request**

```http
GET http://localhost:8080/api/patient/1
Accept: application/json
```

**Response**
```http 
HTTP/1.1 404
Content-Length: 0
Date: Fri, 13 Mar 2026 08:24:10 GMT
```

### Getting a patient – Not Found (404, non-existing id)

**Request**

```http
GET http://localhost:8080/api/patient/9999
Accept: application/json
```

**Response**
```http 
HTTP/1.1 404
Content-Length: 0
Date: Fri, 13 Mar 2026 08:24:10 GMT
```

### Creating a patient – Created (201)

**Request**

```http
POST http://localhost:8080/api/patient
Content-Type: application/json
Accept: application/json

{
  "name": "John Doe",
  "age": 30,
  "bloodType": "A",
  "insured": true,
  "insuranceNumber": "INS-123456"
}
```

**Response**
```http 
HTTP/1.1 201
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 13 Mar 2026 08:37:36 GMT

{
  "age": 30,
  "bloodType": "A",
  "id": 31,
  "insuranceNumber": "INS-123456",
  "insured": true,
  "name": "John Doe"
}
```

### Updating a patient – OK (200)

**Request**

```http
PATCH http://localhost:8080/api/patient/27
Content-Type: application/json
Accept: application/json

{
  "age": 35
}
```

**Response**
```http 
HTTP/1.1 200
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 13 Mar 2026 08:24:10 GMT

{
  "age": 35,
  "bloodType": "A",
  "id": 28,
  "insuranceNumber": "INS-123456",
  "insured": true,
  "name": "John Doe"
}
```

### Updating a patient – Not Found (404)

**Request**

```http
PATCH http://localhost:8080/api/patient/9999
Content-Type: application/json
Accept: application/json

{
  "age": 40
}
```

**Response**
```http 
HTTP/1.1 404
Content-Length: 0
Date: Fri, 13 Mar 2026 08:24:11 GMT
```

### Deleting a patient – Not Found (404)

**Request**

```http
DELETE http://localhost:8080/api/patient/1
Accept: application/json
```

**Response**
```http 
HTTP/1.1 404
Content-Length: 0
Date: Fri, 13 Mar 2026 08:24:11 GMT
```

---
# Week 4

## Users

| Username | Password | Role |
|----------|----------|------|
| alexandra | 1234 | ROLE_USER |
| admin | admin123 | ROLE_ADMIN |

Passwords are hashed using BCrypt in the database.

## Pages

### Public (accessible by anyone)
- [Patient List](http://localhost:8080/patient)
- [Doctor List](http://localhost:8080/doctor)
- [Appointment List](http://localhost:8080/appointment)

### Requires authentication
- [Add Patient](http://localhost:8080/patient/add)
- [Add Doctor](http://localhost:8080/doctor/add)
- [Add Appointment](http://localhost:8080/appointment/add)

## Role-based access

| Action | Anonymous | ROLE_USER | ROLE_ADMIN |
|--------|-----------|-----------|------------|
| View patients / doctors / appointments | yes | yes | yes |
| Add patient / doctor / appointment | no | yes | yes |
| Delete patient / doctor / appointment | no | no | yes |

## Application-specific content for logged-in users

On the **Patient List** page (`/patient`), logged-in users see an info banner:
> "You are logged in and can view full patient details and add new patients. Anonymous users can only view the public patient list."

This banner is hidden for anonymous users. The delete button on each patient card is also only visible to admins.

## Login page

The login page is available at [/login](http://localhost:8080/login).

## Security notes

- CSRF protection is currently disabled
- Passwords are stored as BCrypt hashes
- Users are persisted in the `users` table in PostgreSQL
- The navbar shows the logged-in username and a logout button when authenticated

---
# Week 5

## Users

| Username  | Password  | Role       |
|-----------|-----------|------------|
| alexandra | 1234      | ROLE_USER  |
| admin     | admin123  | ROLE_ADMIN |

Passwords are stored as BCrypt hashes in the database.

## Roles & Access Rights

| Action                              | Guest | ROLE_USER (own) | ROLE_USER (other) | ROLE_ADMIN |
|-------------------------------------|-------|-----------------|-------------------|------------|
| View patient list                   | yes   | yes             | yes               | yes        |
| View patient details                | yes   | yes             | yes               | yes        |
| Add patient                         | no    | yes             | -                 | yes        |
| Edit patient                        | no    | yes             | no                | yes        |
| Delete patient                      | no    | yes             | no                | yes        |
| View doctors                        | yes   | yes             | yes               | yes        |
| Add doctor                          | no    | no              | no                | yes        |
| Edit doctor                         | no    | no              | no                | yes        |
| View appointments                   | yes   | yes             | yes               | yes        |
| Add appointment                     | no    | no              | no                | yes        |

## Hidden UI Elements

Unauthenticated users cannot see:
- Edit and Delete buttons on patient cards and detail pages
- The "Add" navigation links for doctor and appointment (ADMIN only)

Link to patient list: [http://localhost:8080/patient](http://localhost:8080/patient)

## User-Entity Association

Each `Patient` has an `owner` field (many-to-one association with `UserAccount`). When a logged-in user creates a patient, they are automatically set as the owner of that record.

- Only the owner or an admin can edit or delete a patient.
- Two users with the same role (`ROLE_USER`) cannot modify each other's patients.
- Ownership is enforced in the backend (controller checks) and in the UI (buttons are hidden for non-owners).

Link to patient details: [http://localhost:8080/patient/1](http://localhost:8080/patient/1)

## REST API Authentication

- `GET /api/patient/**` — public, no authentication required
- `POST /api/patient/**` — requires authentication
- `PATCH /api/patient/**` — requires authentication
- `DELETE /api/patient/**` — requires authentication

## CSRF Protection

CSRF protection is enabled for all HTML form submissions. Every POST form includes a hidden `_csrf` token field.
The REST API endpoints under `/api/**` are excluded from CSRF protection as they are called via JavaScript fetch with a CSRF header.

---
# Week 6

## Spring profiles

This application uses Spring profiles to separate development and testing configuration:

- `dev`: used for local development.
    - Connects to the `hospital` PostgreSQL database.
    - Configuration is in `src/main/resources/application-dev.properties`, merged with `application.properties` when the `dev` profile is active.

- `test`: used for automated tests.
    - Connects to the separate `hospital_test` PostgreSQL database.
    - Configuration is in `src/test/resources/application-test.properties`, which is merged with the main `application.properties` when the `test` profile is active.
    - Test classes are annotated with `@ActiveProfiles("test")`, so the `test` profile is automatically applied during test execution.

This setup ensures that tests never touch development data and always run against an isolated test database.

## Running the application

For development, start the application with the `dev` profile:

```bash
SPRING_PROFILES_ACTIVE=dev ./gradlew bootRun
```

This will use the `hospital` database and the settings from `application-dev.properties`.

## Running the tests

Make sure the `hospital_test` PostgreSQL database exists locally.

Run all tests with the `test` profile:

```bash
SPRING_PROFILES_ACTIVE=test ./gradlew test
```

All test classes also use `@ActiveProfiles("test")`, so they use the `test` profile and the `hospital_test` database regardless of the default profile.

---
# Week 7

Made fixes according to the feedback received.

---
# Week 8

## Test data and seeding strategy

- The development seeding logic is not used in the `test` profile.
- Each test creates **only the data it needs** using `@BeforeEach` and repository inserts.
- Repositories are cleared between tests to avoid side effects between test methods.
- The `hospital_test` database is used exclusively for test runs (as configured in Week 6).

## Single command test execution

All tests can be executed with a single command:

```bash
./gradlew test
```

Because the test classes are annotated with `@ActiveProfiles("test")`, this command automatically uses the `test` profile and the `hospital_test` database (no extra flags needed).

## MVC integration tests

Class containing MVC integration tests:

- `PatientControllerMvcTest`

This class verifies:

- the patient search page with a query parameter
- the patient details page with a path variable
- returned view names and model attributes such as `patients`, `patient`, `doctors`, `appointments`, and `canEdit`

## API integration tests

Class containing API integration tests:

- `PatientControllerApiTest`

This class verifies:

- `GET /api/patient/{id}` returns `200 OK` and the expected JSON when the patient exists
- `GET /api/patient/{id}` returns `404 Not Found` when the patient does not exist

## Role verification tests

Class containing role verification tests:

- `PatientControllerSecurityTest`

This class verifies the authorization requirement that only the owner of a patient record and the administrator may update or delete that record.

Tested scenarios include:

- owner can delete own patient
- admin can delete any patient
- another user cannot delete someone else’s patient
- owner can open the edit form
- admin can open the edit form
- another user cannot open the edit form

These tests use MockMvc together with Spring Security request post-processors:

- authenticated users such as owner, other user, and admin
- CSRF tokens for protected POST requests

---
# Week 9

## Build, run, and test

Run the application:
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

Run all tests:
```bash
./gradlew test
```

The test classes use the `test` Spring profile via `@ActiveProfiles("test")`.

### Test classes

Mocking tests:
- `PatientServiceUnitTest`

'verify' tests:
- `PatientServiceUnitTest`
- `PatientControllerUnitTest`

---
# Week 9

## Test report

A recent successful pipeline test report can be found on GitLab here: [GitLab test report](https://gitlab.com/kdg-ti/programming-5/projects-25-26/acs202/alexandra.petre/spring-backend/-/pipelines/2499100400/test_report).

---
# Week 10

## What was added

The Spring Boot backend was updated so that a separate frontend client application can communicate with it.

### Patient search endpoint

A REST endpoint was used to search patients by name:

```http
GET /api/patient/search?name=Green
```

This endpoint returns matching patients as JSON.

### Patient create endpoint

A REST endpoint was used to create a new patient:

```http
POST /api/patient
```

The request body is JSON and contains patient data such as:
- name
- age
- bloodType
- insured
- insuranceNumber
- imageUrl

### Security configuration changes

The backend security was updated for the separate Client project:
- `GET /api/patient/**` is public
- `POST /api/patient` is public for Client project testing
- `PATCH` and `DELETE` remain protected

### CSRF configuration changes

CSRF protection was disabled for the patient creation endpoint used by the separate Client project.

### CORS configuration

CORS was enabled so that only the Client frontend can access the backend:

```text
http://localhost:9000
```
---

# Week 11

The application now uses an integrated frontend build pipeline inside the Spring Boot project. Shared styling, Bootstrap JavaScript, page-specific scripts, and Sass-based customization are bundled and loaded through Thymeleaf templates, replacing the previous static CSS and JS setup.

## What was added

- A frontend structure:
  - `src/main/js`
  - `src/main/scss`
- A shared `site.js` entry file that imports the global stylesheet and Bootstrap JavaScript.
- A shared `site.scss` stylesheet for Bootstrap theming and common styling.
- Page-specific JavaScript and SCSS bundles generated through Webpack.

### Frontend build setup

The project uses npm dependencies together with Gradle integration for frontend bundling.

Main dependencies and tools:
- `webpack`
- `webpack-cli`
- `sass`
- `sass-loader`
- `css-loader`
- `mini-css-extract-plugin`
- `bootstrap`
- `@popperjs/core`
- `bootstrap-icons` 

### Styling structure

The SCSS was split into shared and page-specific files:
- `site.scss` for shared styling and Bootstrap imports
- `variables.scss` for custom theme variables
- `custom.scss` and `navbar.scss` for reusable components
- separate SCSS files such as `home.scss` and `error.scss` for page-specific styling

Bootstrap customization is loaded through Sass before importing Bootstrap itself.

### Thymeleaf integration

Thymeleaf templates were updated to load generated bundle files instead of raw frontend source files.

Examples:
- `/js/bundle-site.js`
- `/css/bundle-site.css`
- page-specific bundles such as `/js/bundle-patient-details.js`

### Build commands

Frontend dependencies are installed with:

```bash
./gradlew npmInstall
```

Frontend bundles are generated with:

```bash
./gradlew npm_run_build
```

Webpack must be rebuilt whenever JavaScript or SCSS files are changed.

### CSV patient image fix

When importing patients from CSV, photo URLs were being saved correctly, but the app still showed the default image. The problem was in `PatientController.preparePatientImage()`: it treated every non-`uploads/` image path as a local file, prepended `uploads/`, and then checked whether that file existed.

That broke external URLs from the CSV, because a valid URL like `https://exampleimage/png` became `uploads/https://exampleimage/png`, which does not exist on disk. As a result, `imageUrl` was set to `null`, and the fallback image was displayed.

### Fix

`preparePatientImage()` was updated so that:

- external URLs starting with `http://`, `https://`, or `//` are kept as-is
- only local image paths are converted to `uploads/...`
- the filesystem existence check is only done for local uploaded files

This allows both types of patient photos to work correctly:

- manually uploaded images stored in `uploads/...`
- CSV-imported patients with external image URLs