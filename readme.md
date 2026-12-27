# ImagineFrame

ImagineFrame is a web application developed as a group project for the **Software Engineering** course at the **University of Antwerp**.

## Project overview

The course project aimed to give students practical experience in developing a web application as a team while following Agile software development practices.

The team consisted of five students. The work was organized into **three sprints**. Requirements were grouped into *epochs* and broken down into *user stories*, which were used to plan and track the implementation of the application's features.

This repository preserves the application and the development history produced during the course. It is an academic project and is no longer actively maintained or deployed in production.

## My contributions

My main responsibilities in the group project were:

- **User management:** implementation of user-related functionality, including registration, login and authentication.
- **Backend testing:** implementation and execution of tests for the backend.
- **CI/CD pipeline:** contribution to the configuration and maintenance of the continuous integration and continuous deployment pipeline.

## Technology stack

- **Backend:** Java 17, Spring Boot, Spring Security, Spring Data JPA and Maven.
- **Frontend:** Vue 3, Vite and Vue Router.
- **Databases:** H2 for development and MySQL for the Docker/production profile.
- **Testing:** JUnit and Spring Boot Test.
- **Containerization:** Docker.
- **CI/CD:** GitLab CI/CD (used during the university course).

## Prerequisites

For local development:

- Java JDK 17 or a compatible JDK supported by the project.
- Node.js and npm.

For the Docker deployment example:

- Docker Engine or Docker Desktop.

## Run in development mode

The backend's Maven `DEV` profile is activated by default in `backend/pom.xml`. In development mode, the backend uses an in-memory H2 database.

### 1. Start the backend

Open a terminal in the `backend` directory and run:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS/Git Bash:**

```bash
./mvnw spring-boot:run
```

The backend is expected to be available at `http://localhost:8080`.

### 2. Start the frontend

Open another terminal in the `frontend` directory and run:

```bash
npm install
npm run dev
```

The Vite development server is expected to be available at `http://localhost:3000`.

The development frontend configuration is stored in `frontend/.env.development`. It points the frontend to the local backend. These `VITE_` variables are public build-time configuration and must not contain passwords, tokens or other secrets.

## Run the Docker deployment example

The following instructions reproduce a local, single-machine deployment using the project's Dockerfiles. They are intended for demonstration and testing, not as a hardened public production setup.

The example exposes the frontend on port `3002` and the backend on port `8081`. MySQL is reachable by the backend through a Docker network and is not published on a host port.

### 1. Configure the production profile

Before building the images, review the following files:

- `backend/src/main/resources/application-PROD.properties`
- `backend/src/main/resources/application.properties`
- `frontend/.env.production`

Use local addresses for this example. For a real host, replace them with the appropriate public URLs.

Set the frontend build-time configuration in `frontend/.env.production`:

```dotenv
VITE_API_URL=http://localhost:8081
VITE_FE_URL=http://localhost:3002
```

In `application-PROD.properties`, configure the frontend/backend addresses for the local example:

```properties
FE_url=http://localhost:3002/
FE_address=http://127.0.0.1:3002
BE_url=http://localhost:8081
```

The database and integration credentials must be read from environment variables, not committed as literal values. The property placeholders in the configuration should use the following names:

```properties
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
paypal.client-id=${PAYPAL_CLIENT_ID:demo-client-id}
paypal.client-secret=${PAYPAL_CLIENT_SECRET:demo-client-secret}
```

In `application.properties`, use an environment variable for the JWT signing secret and make email sending optional when no password is configured:

```properties
jwt_secret=${JWT_SECRET}
mail_password=${MAIL_PASSWORD:}
```

Do not commit a real `.env` file or real credentials. Supply values in the deployment environment. The `demo-*` PayPal values are placeholders and do not enable PayPal operations.

### 2. Set deployment variables

The following PowerShell variables are examples. Replace the placeholder values locally; do not put real values in this README or commit them to Git.

```powershell
$env:MYSQL_ROOT_PASSWORD = "<choose-a-local-root-password>"
$env:DB_PASSWORD = "<choose-a-local-app-database-password>"
$env:JWT_SECRET = "<generate-a-long-random-secret>"
$env:PAYPAL_CLIENT_ID = "<sandbox-client-id-or-placeholder>"
$env:PAYPAL_CLIENT_SECRET = "<sandbox-client-secret-or-placeholder>"
$env:MAIL_PASSWORD = "<email-app-password-or-empty>"
```

If the application does not need PayPal or email functionality for the demonstration, leave those integrations unconfigured and do not provide real credentials. Features depending on those integrations will not work without valid configuration.

### 3. Create the Docker network and MySQL container

Run these commands from PowerShell:

```powershell
docker network create imagineframe

docker run -d `
  --name mysql-container `
  --network imagineframe `
  -e MYSQL_ROOT_PASSWORD="$env:MYSQL_ROOT_PASSWORD" `
  -e MYSQL_DATABASE=Imagineframe `
  -e MYSQL_USER=imagineframe `
  -e MYSQL_PASSWORD="$env:DB_PASSWORD" `
  mysql:9.2.0
```

This creates the `Imagineframe` database and a dedicated application user. The database is not exposed directly on a host port. Wait until MySQL has finished starting before launching the backend.

### 4. Build and run the backend

From the `backend` directory:

```powershell
docker build -t imagineframe-backend:local .

docker run -d `
  --name imagineframe-backend `
  --network imagineframe `
  -p 8081:8080 `
  -e MYSQL_URL=mysql-container `
  -e DB_USER=imagineframe `
  -e DB_PASSWORD="$env:DB_PASSWORD" `
  -e JWT_SECRET="$env:JWT_SECRET" `
  -e PAYPAL_CLIENT_ID="$env:PAYPAL_CLIENT_ID" `
  -e PAYPAL_CLIENT_SECRET="$env:PAYPAL_CLIENT_SECRET" `
  -e MAIL_PASSWORD="$env:MAIL_PASSWORD" `
  imagineframe-backend:local
```

The backend container is published on `http://localhost:8081`. The Dockerfile builds the backend using the Maven `PROD` profile.

### 5. Build and run the frontend

Make sure `frontend/.env.production` contains the correct API URL **before** building. Vite embeds `VITE_` variables into the frontend build, so changing them after the image has been built will not update the existing image.

From the `frontend` directory:

```powershell
docker build -t imagineframe-frontend:local .

docker run -d `
  --name imagineframe-frontend `
  --network imagineframe `
  -p 3002:80 `
  imagineframe-frontend:local
```

The frontend is available at `http://localhost:3002`.

### 6. Stop and remove the example containers

```powershell
docker stop imagineframe-frontend imagineframe-backend mysql-container
docker rm imagineframe-frontend imagineframe-backend mysql-container
docker network rm imagineframe
```

## CI/CD

During the course, the project used GitLab CI/CD. The `.gitlab-ci.yml` file is retained as part of the project's development history. Its original jobs and deployment environment depended on university-hosted GitLab runners, server infrastructure and registry settings, which are not available in this repository's current context.

The historical pipeline is therefore provided for reference only. It is not expected to deploy this project from GitHub without adapting the runner, registry, secrets and deployment configuration. No GitHub Actions workflow is configured by default.

## Project status

ImagineFrame was developed for academic purposes as part of the Software Engineering course at the University of Antwerp. The application is no longer actively maintained or deployed in production. This repository is intended to document the application, the Agile development process and the work carried out during the course.
