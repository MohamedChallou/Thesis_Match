# ThesisMatch

[![Build](https://github.com/MohamedChallou/Thesis_Match/actions/workflows/build.yml/badge.svg)](https://github.com/MohamedChallou/Thesis_Match/actions/workflows/build.yml)

[Deutsch](README.md) | **English**

A web application that matches students with thesis topics and supervisors. Students enter the courses they have passed and their interests, and get a list of topics sorted by how well they match. The user interface is in German.

Built as a team project in the course Programmierpraktikum 2 at Heinrich Heine University Düsseldorf (winter semester 2025/26) and revised since.

**My part in the team:** database integration, separating the domain from persistence, the application services, the ArchUnit test and first versions of several HTML pages with Thymeleaf. The [contributors page](https://github.com/MohamedChallou/Thesis_Match/graphs/contributors) lists everyone involved.

![Matching results](docs/screenshots/matching.png)

<details>
<summary>More screenshots</summary>

![Selecting courses and interests](docs/screenshots/matching-auswahl.png)
![Browsing topics](docs/screenshots/themen.png)

</details>

All names and topics in the screenshots are fictional.

## Features

| Role | What they can do |
|---|---|
| Students | Search and filter supervisors and topics, run the matching |
| Supervisors | Edit their own profile, add and delete topics |
| Admins | Add and delete supervisors |

Users sign in with GitHub (OAuth2).

## Tech stack

- Java 21, Spring Boot 3.5, Spring Security, Thymeleaf
- PostgreSQL, Spring Data JDBC, Flyway
- JUnit 5, Mockito, Testcontainers, ArchUnit, SpotBugs
- Docker Compose, GitHub Actions

## Architecture

The application follows the onion architecture. Dependencies only point inwards:

```mermaid
flowchart LR
    web[web<br/>controllers, forms] --> app
    config[config<br/>login, roles] --> app
    persistence[persistence<br/>Spring Data JDBC] --> app
    app[application<br/>use cases, repository interface] --> domain[domain<br/>Betreuer, Thema, Matching]
```

- The domain depends only on the JDK. It also contains the matching calculation.
- `Betreuer` (supervisor) is the aggregate, and topics are only changed through it.
- Optimistic locking keeps concurrent changes from overwriting each other.
- ArchUnit checks these rules on every build.

See the [arc42 documentation](docs/arc42.md) (in German) for details.

## Getting started

You need Docker.

1. Create a [GitHub OAuth app](https://github.com/settings/developers) with the callback URL `http://localhost:8080/login/oauth2/code/github`.
2. Copy `.env.example` to `.env` and fill in `CLIENT_ID`, `CLIENT_SECRET` and your numeric GitHub ID in `SECURITY_ADMINS`. You can find the ID at `https://api.github.com/users/<login>`.
3. Start the application:

   ```bash
   docker compose up --build
   ```

The application then runs at <http://localhost:8080>. Sign in as an admin to add the first supervisors.

For development, you can run only the database in a container. The application itself then needs Java 21:

```bash
docker compose up -d database
CLIENT_ID=... CLIENT_SECRET=... SECURITY_ADMINS=... ./gradlew bootRun
```

## Tests

```bash
./gradlew build
```

This runs all tests, the architecture rules and SpotBugs. Docker must be running because the integration tests start a PostgreSQL database in a container.
