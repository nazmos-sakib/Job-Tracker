# Job Application Tracker

Java 21, Spring Boot, Spring Security, Thymeleaf and Spring Data JPA. PostgreSQL is managed separately, including its schema.

## First launch

1. Set up PostgreSQL and create the schema using [database/README.md](database/README.md).
2. Copy the root `.env.example` to `.env` and replace the login credentials.
3. Start the app from the project directory.

```sh
set -a
. ./.env
set +a
mvn spring-boot:run
```

Open http://localhost:8080 and sign in using TRACKER_USERNAME and TRACKER_PASSWORD. On first login the database setup page asks for the JDBC URL, database username and password. For example, `jdbc:postgresql://192.168.2.100:2412/jobtracker`. Test, save and restart from the page. The tracker opens after the restart; sign in again if needed.

## Connection settings

The app saves the connection in `~/.config/job-tracker/database.properties` on the machine running Java. Override the location with the JVM option `-Dtracker.config.file=/absolute/path/database.properties` (for Maven, use `MAVEN_OPTS` or `-Dspring-boot.run.jvmArguments`). On POSIX systems the saved file is owner-readable and writable. It contains the database password in plaintext, so protect the file, account and backups. On Windows configure the file ACL to restrict access to your account.

Use Database settings on the homepage to change the connection. When the database is unreachable on startup, sign in and use setup to repair the connection. The app never creates or modifies the schema. Hibernate validates it when connecting. If validation fails, correct the schema manually or remove the saved connection file while the app is stopped to return to setup.

The connection file survives application replacement. Delete it while the app is stopped to reset setup. For Docker deployments, mount persistent storage at the configured path. Login credentials remain environment variables and are BCrypt-hashed in memory at startup.

## Usage

Development includes Java and Android. Search, status filtering and sorting operate on the loaded browser data. Select All categories to search across all job types. Refresh reloads from PostgreSQL. Add and Edit use validated forms. Status changes are saved immediately after server confirmation.

## Build and tests

```sh
mvn test
mvn package
```

Tests use H2 and cover authentication, CSRF, creation, updates, validation and missing records. The executable JAR is in `target/`. For a packaged launch export the login variables and run `java -jar target/job-tracker-1.0.0.jar`.

For deployment beyond localhost, use HTTPS and restrict network access to the application and database.

## MCP Server

Job Tracker provides a stateless MCP server over HTTP,
allowing compatible AI agents to record job applications.

### Configuration

Generate a dedicated authentication token:

```sh
openssl rand -hex 32
```

Set the generated token in the application environment:

```dotenv
MCP_API_TOKEN=your_generated_token
```

MCP access is denied when the token is empty or missing.

### Endpoint

- Local development: `http://localhost:8080/mcp`
- Docker deployment: `http://<server-ip>:9090/mcp`
- Remote deployment: `https://<domain>/mcp`

Use HTTPS for remote connections.

### Authentication

Clients must supply the following HTTP header:

```http
Authorization: Bearer <MCP_API_TOKEN>
```

The current implementation supports non-browser clients
that can provide custom authorization headers.

### Available tools

| Tool | Description |
|---|---|
| `add_job_application` | Records a submitted job application |

Required arguments:

- `applicationDate` (YYYY-MM-DD)
- `jobTitle`
- `companyName`
- `jobType`
- `applicationMethod`

Optional arguments:

- `location`
- `jobPostingUrl`
- `contactPerson`
- `jobId`
- `notes`

New applications receive the status `APPLIED`.

Reading, updating and deleting applications through MCP
are not supported.

### Deployment

Pass MCP_API_TOKEN to the application container through
the Docker Compose environment configuration.

The MCP server shares the existing application port.
No additional database connection or container is required.