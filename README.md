# Applications MCP

A MCP server for tracking job applications.

The learning goal of this project is to implement a simple MCP server.

## Available tools

- `track_application` - Track a new job application with status `APPLIED`. New company and location names are created automatically.
  - Required arguments:
    - `company` (string): Company name
    - `position` (string): Position title
  - Optional arguments:
    - `submittedDate` (string): Date the application was submitted (ISO-8601, e.g. `2026-12-04`). Defaults to today.
    - `resumeVersion` (string): Resume version used for this application
    - `url` (string): Job posting URL
    - `locations` (string[]): Unique location names for the position

- `list_applications` - List all tracked job applications, most recently submitted first.

- `update_application_details` - Update the details of an existing job application by ID. Only provided fields are changed.
  - Required arguments:
    - `id` (integer): ID of the job application to update
  - Optional arguments:
    - `company` (string): New company name
    - `position` (string): New position title
    - `status` (string): New application status, either `APPLIED` or `PENDING`. Setting a status on a closed application reopens it and clears its closed date.
    - `submittedDate` (string): New submitted date (ISO-8601)
    - `resumeVersion` (string): New resume version
    - `url` (string): New job posting URL
    - `locations` (string[]): Replacement set of location names
  - Applications cannot be closed with this tool; use `close_application` instead.

- `close_application` - Close an existing job application by ID, setting its status to `CLOSED`.
  - Required arguments:
    - `id` (integer): ID of the job application to close
  - Optional arguments:
    - `closedDate` (string): Date the application was closed (ISO-8601). Defaults to today.

- `remove_application` - Permanently remove a job application by ID. Returns the removed application.
  - Required arguments:
    - `id` (integer): ID of the job application to remove

- `list_companies` - List the names of all known companies. Reuse these names to stay consistent with existing entries.

- `list_locations` - List the names of all known locations. Reuse these names to stay consistent with existing entries.

Every tool that returns an application uses the same shape: `id`, `company`, `position`, `status`, `submittedDate`, `closedDate`, `resumeVersion`, `url` and `locations`. Company and location names are matched case-insensitively, so `Acme` and `acme` refer to the same company.

## Getting started

Requires Java 27.

```bash
./mvnw clean package
```

**Streamable HTTP (Default)**

```bash
java -jar target/applications-mcp.jar
```

**STDIO**

```bash
APPLICATIONS_DB=/absolute/path/to/app.db \
java -jar target/applications-mcp.jar --spring.profiles.active=stdio
```

## Configuration

### Claude Desktop

Add to your Claude settings

<details>
<summary>Using jar file</summary>

```json
{
  "mcpServers": {
    "job-applications": {
      "command": "java",
      "args": [
        "-jar",
        "/absolute/path/to/applications-mcp.jar",
        "--spring.profiles.active=stdio"
      ],
      "env": {
        "APPLICATIONS_DB": "/absolute/path/to/app.db"
      }
    }
  }
}
```

</details>

<details>
<summary>Using Docker</summary>

[Image repository](https://hub.docker.com/repository/docker/jackie565/applications-mcp)

```json
{
  "mcpServers": {
    "job-applications": {
      "command": "docker",
      "args": [
        "run",
        "-i",
        "--rm",
        "-e",
        "SPRING_PROFILES_ACTIVE=stdio",
        "-v",
        "applications-data:/app/data",
        "jackie565/applications-mcp:latest"
      ]
    }
  }
}
```

</details>
