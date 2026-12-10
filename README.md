# Applications MCP

A MCP server for tracking job applications.

The learning goal of this project is to implement a simple MCP server.

## MCP Server API

Available MCP tools

| Tool name                       | Description                                                                                                                    |
| ------------------------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| `track_applications`            | Track one or more new job applications. Each starts as `APPLIED` with a submitted date of today unless given.                  |
| `track_historical_applications` | Track one or more past job applications with an explicit status, submitted date and, for `CLOSED` applications, a closed date. |
| `list_applications`             | List all tracked job applications, most recently submitted first.                                                              |
| `update_application_details`    | Update the details of an existing job application by ID. Only provided fields are changed.                                     |
| `close_application`             | Close an existing job application by ID, setting its status to `CLOSED`.                                                       |
| `remove_application`            | Permanently remove a job application by ID.                                                                                    |
| `list_companies`                | List the names of all known companies.                                                                                         |
| `list_locations`                | List the names of all known locations.                                                                                         |

Available MCP prompts

| Command name                     | Description                                                                                                                                   |
| -------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------- |
| `import_historical_applications` | Import past job applications into the tracker. Optionally takes a `source` describing where to import from e.g. CSV file, email, or clipboard |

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
