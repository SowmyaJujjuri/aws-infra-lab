# AWS Infra Lab architecture

The URL shortener runs on a laptop in three ways. You can run Spring Boot directly against local PostgreSQL, start both services with Docker Compose, or deploy them to a local Kubernetes cluster with kind.

## From the browser to PostgreSQL

```mermaid
flowchart TB
    Browser["Browser · HTML, CSS, JS"]
    Curl["curl"]
    Web["Spring Boot · Tomcat"]
    Controller["UrlController"]
    Repository["EntryRepository · Base62"]
    JDBC["JdbcClient · PostgreSQL driver"]
    Postgres[("PostgreSQL")]
    Flyway["Flyway · SQL migration"]
    Actuator["Actuator · health probes"]

    Web -->|"static UI"| Browser
    Browser -->|"fetch / JSON"| Web
    Curl -->|"HTTP"| Web
    Web --> Controller --> Repository --> JDBC --> Postgres
    Flyway -.->|"schema"| JDBC
    Web -.-> Actuator
    Actuator -.->|"database check"| JDBC
```

- **Frontend.** Spring Boot serves [the browser UI](../src/main/resources/static/frontend/index.html) from the same JAR as the API. [`api.js`](../src/main/resources/static/frontend/api.js) contains the four `fetch()` calls. `app.js` handles forms, results, and copy and delete actions.
- **Java API.** Spring MVC routes HTTP requests to [`UrlController`](../src/main/java/com/example/awsinfralab/url/UrlController.java). Jackson reads the JSON request into `CreateEntryRequest` and writes saved `Entry` objects as JSON when the route returns them.
- **Data access.** [`EntryRepository`](../src/main/java/com/example/awsinfralab/url/EntryRepository.java) uses Spring `JdbcClient` with parameterized SQL. HikariCP manages the connection pool, and the PostgreSQL JDBC driver talks to the database. To create a link, the repository gets an ID from `entry_id_seq`, encodes it with Base62, formats the short URL, and inserts the row.
- **Schema and health.** Flyway applies [`V1__create_entries.sql`](../src/main/resources/db/migration/V1__create_entries.sql) to create the sequence and the `entries` table. The table uses `short_url` as its primary key and keeps `id` unique. Actuator exposes health endpoints. The kind manifests use startup, liveness, and readiness probes, with a database check included in readiness.

| Request | What it does | Response on success |
| --- | --- | --- |
| `GET /` | Lists saved entries | `200` with a JSON array |
| `POST /entry` | Saves the `long_url` from the JSON request | `201` with the saved entry |
| `GET /entry?shortUrl=...` | Looks up an entry by its short URL | `200` with the destination as plain text |
| `DELETE /entry?shortUrl=...` | Deletes the matching entry | `204` with an empty body |

The lookup and delete routes return `404` for a missing entry. The generated `sj-test…com` values are lab identifiers. Use the lookup API or the frontend’s **Find a destination** form to resolve them.

## From source code to local containers

```mermaid
flowchart TB
    GitHub["Git · GitHub"] --> Source["Source · pom.xml"]
    Source -->|"Maven Wrapper · JDK"| Jar["Executable JAR"]
    Jar -->|"Dockerfile · Temurin 17"| Image["Docker app image"]

    Image -->|"Docker Compose"| ComposeApp["App container"]
    ComposeApp -->|"db:5432"| ComposeDB[("PostgreSQL container")]
    ComposeDB --> ComposeVolume[("Docker named volume")]

    Image -->|"kind load"| KindImage["kind · containerd image cache"]
    KindImage --> AppPod["App Pod"]
    Kubectl["kubectl"] -->|"applies YAML"| Control["Kubernetes control plane"]
    Control -.-> Deployment["App Deployment"]
    Control -.-> StatefulSet["Database StatefulSet"]
    Deployment -.-> AppPod
    StatefulSet -.-> DbPod[("PostgreSQL Pod · db-0")]
    AppSvc["App Service · 8080"] --> AppPod
    AppPod --> DbSvc["Database Service · 5432"]
    DbSvc --> DbPod
    DbPod --> PVC[("PVC · data-db-0")]
```

| Run mode | How you reach the UI | Where the rows live |
| --- | --- | --- |
| Direct from the Mac terminal | `./mvnw spring-boot:run`, then `127.0.0.1:8080/frontend/index.html` | The PostgreSQL installation on the Mac |
| Docker Compose | Published host port `8080`, or the host port you choose in [`compose.yaml`](../compose.yaml) | PostgreSQL 17 in its own container, using the `postgres_data` named volume |
| kind | `kubectl port-forward service/app 8082:8080`, then `127.0.0.1:8082/frontend/index.html` | PostgreSQL 17 in `db-0`, using the `data-db-0` persistent volume claim |

**Build and delivery.** The Maven Wrapper reads [`pom.xml`](../pom.xml), builds the Java 17 app, and packages the frontend and migration in the JAR. The [Dockerfile](../Dockerfile) copies the JAR into an Eclipse Temurin 17 image. The lab image is tagged `aws-infra-lab:week1`. `kind load docker-image` copies it into the local cluster’s image cache.

**Kubernetes.** Docker Desktop runs the kind node on the laptop. On that node, the control plane manages the resources declared in [`k8s/app.yaml`](../k8s/app.yaml) and [`k8s/db.yaml`](../k8s/db.yaml). The app Service selects the app Pod. The headless database Service gives the app the hostname `db`. A runtime Secret supplies the database password. The StatefulSet gives its one database Pod the stable name `db-0` and reconnects the existing claim when that Pod is replaced.

**Storage drill.** The `db-0` UID changed during the Day 2 exercise, confirming Pod replacement. To verify persistence, also compare the PVC UID and look up the same short URL afterward. For the image drill, `kubectl describe pod` and `kubectl get events` show why the new Pod cannot pull the deliberately missing tag. `kubectl rollout undo` restores the prior app revision.

## Tools used along the way

| Tool | Role in this lab |
| --- | --- |
| Spring Initializr, JDK, Maven Wrapper | Scaffold the app, compile Java, and package the executable JAR |
| Spring Boot, Spring MVC, Tomcat, Jackson | Run the web server, route requests, and handle JSON |
| Spring Boot DevTools | Restart the development app after compiled classes change |
| PostgreSQL, SQL, Flyway, JdbcClient, HikariCP, PostgreSQL JDBC driver | Define the schema, save URLs, and manage database connections |
| Spring Boot Actuator, `pg_isready` | Check whether the app and PostgreSQL are ready |
| HTML, CSS, JavaScript, browser Fetch API, Node.js | Build the frontend and check the shape of its API calls |
| Git, GitHub | Track changes and host the project source |
| Docker Desktop, Docker CLI, Dockerfile, Eclipse Temurin, Docker Compose | Build the app image and run the local app and database containers |
| Homebrew, kind, Kubernetes, containerd | Set up and run the local Kubernetes lab |
| `kubectl`, `crictl`, `docker exec` | Deploy workloads, forward ports, inspect Pods and events, and explore images on the kind node |
| CoreDNS, kindnet, local-path provisioner | Resolve Service names, connect Pods, and provision storage in kind |
| Terminal, `curl`, `psql`, `lsof` | Run lab commands, smoke-test HTTP, inspect database rows, and diagnose host port conflicts |

See the [Docker Compose quick start](../README.md#run-locally-with-docker-compose) to run the app. The AWS deployment is a later phase of the lab.
