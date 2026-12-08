# AWS Infra Lab

A Spring Boot URL shortener with a browser UI and PostgreSQL storage. Docker Compose runs the app and database together on your machine. The UI lets you create, look up, copy, and delete saved URLs.

See [Architecture and tooling](docs/architecture.md) for the request flow, container build, and local Kubernetes lab.

## Prerequisites

- Git
- Docker with the Docker Compose plugin. Docker Desktop includes both on macOS and Windows. On Linux, Docker Engine with the Compose plugin works too.
- JDK 17 or newer to build the app. Use the Maven Wrapper included in the repository.

Start Docker and check that `docker info`, `docker compose version`, and `java -version` work in your terminal.

## Run locally with Docker Compose

1. Clone the repo and enter it.

   ```sh
   git clone https://github.com/SowmyaJujjuri/aws-infra-lab.git
   cd aws-infra-lab
   ```

2. Create a file named `.env` next to `compose.yaml` and choose a password for the local Docker database.

   ```dotenv
   POSTGRES_PASSWORD=replace-with-your-local-password
   ```

   Compose uses this password for both PostgreSQL and the app's database connection. The project excludes `.env` from Git and the Docker build context.

3. Build the executable JAR. The Dockerfile copies this file from `target/` into the app image.

   macOS or Linux

   ```sh
   ./mvnw -DskipTests package
   ```

   Windows PowerShell

   ```powershell
   .\mvnw.cmd "-DskipTests" package
   ```

4. Validate the configuration and start both containers.

   ```sh
   docker compose config --quiet
   docker compose up --build -d
   docker compose ps
   ```

   Compose waits for PostgreSQL to become healthy before starting Spring Boot. Flyway creates the tables in the new database on the first run.

5. Open the [URL shortener](http://127.0.0.1:8080/frontend/index.html) and create a test URL. You can also check [application health](http://127.0.0.1:8080/actuator/health) for a status of `UP`.

## Stop or rebuild

- Run `docker compose stop` to stop both services. Run `docker compose up -d` to start them again.
- After changing the code, run the same Maven build command and then `docker compose up --build -d` to pick up the new JAR.
- Run `docker compose down` to remove the containers and keep your database in the `postgres_data` volume. Use `docker compose down -v` only when you intend to delete the local database data.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| Compose reports a missing `POSTGRES_PASSWORD` | Check that the file is named exactly `.env`, is next to `compose.yaml`, and contains a nonempty value. |
| Port `8080` is already in use | In `compose.yaml`, change the app's port mapping to `"127.0.0.1:8081:8080"`, rerun `docker compose up -d`, and open [the UI on port 8081](http://127.0.0.1:8081/frontend/index.html). |
| Docker cannot find the JAR | Run the Maven build first and confirm that `target/` contains the executable `.jar` file. |
| The app does not start | Run `docker compose logs app db`. If you changed `.env` after PostgreSQL was initialized, put the original password back. PostgreSQL sets the initial password when it creates the database volume. |
