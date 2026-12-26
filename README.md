# ThesisMatch

[![Build](https://github.com/MohamedChallou/Thesis_Match/actions/workflows/build.yml/badge.svg)](https://github.com/MohamedChallou/Thesis_Match/actions/workflows/build.yml)

**Deutsch** | [English](README.en.md)

Webanwendung, die Studierende mit passenden Themen und Betreuenden für ihre Abschlussarbeit zusammenbringt. Studierende geben bestandene Kurse und Interessen an und erhalten eine nach Übereinstimmung sortierte Liste von Themen.

Entstanden als Teamprojekt im Programmierpraktikum 2 an der Heinrich-Heine-Universität Düsseldorf (Wintersemester 2025/26) und danach weiter überarbeitet.

**Mein Anteil im Team:** Datenbankanbindung, Trennung von Domäne und Persistenz, Application Services, der ArchUnit-Test und erste Fassungen mehrerer HTML-Seiten mit Thymeleaf. Alle Beteiligten zeigt die [Übersicht der Beitragenden](https://github.com/MohamedChallou/Thesis_Match/graphs/contributors).

![Ergebnisse des Matchings](docs/screenshots/matching.png)

<details>
<summary>Weitere Screenshots</summary>

![Auswahl von Kursen und Interessen](docs/screenshots/matching-auswahl.png)
![Themen durchsuchen](docs/screenshots/themen.png)

</details>

Alle Namen und Themen in den Screenshots sind erfunden.

## Funktionen

| Rolle | Möglichkeiten |
|---|---|
| Studierende | Betreuende und Themen durchsuchen und filtern, Matching durchführen |
| Betreuende | Eigenes Profil bearbeiten, Themen anlegen und löschen |
| Admins | Betreuende anlegen und löschen |

Die Anmeldung läuft über GitHub (OAuth2).

## Technik

- Java 21, Spring Boot 3.5, Spring Security, Thymeleaf
- PostgreSQL, Spring Data JDBC, Flyway
- JUnit 5, Mockito, Testcontainers, ArchUnit, SpotBugs
- Docker Compose, GitHub Actions

## Architektur

Die Anwendung folgt der Onion-Architektur. Abhängigkeiten zeigen nur nach innen:

```mermaid
flowchart LR
    web[web<br/>Controller, Formulare] --> app
    config[config<br/>Login, Rollen] --> app
    persistence[persistence<br/>Spring Data JDBC] --> app
    app[application<br/>Anwendungsfälle, Repository-Interface] --> domain[domain<br/>Betreuer, Thema, Matching]
```

- Die Domäne hängt nur vom JDK ab. Dort liegt auch die Berechnung des Matchings.
- `Betreuer` ist das Aggregat, Themen werden nur darüber geändert.
- Optimistic Locking verhindert, dass gleichzeitige Änderungen sich überschreiben.
- ArchUnit prüft diese Regeln bei jedem Build.

Mehr dazu in der [arc42-Dokumentation](docs/arc42.md).

## Starten

Voraussetzung ist Docker.

1. Eine [GitHub OAuth App](https://github.com/settings/developers) mit der Callback-URL `http://localhost:8080/login/oauth2/code/github` anlegen.
2. `.env.example` nach `.env` kopieren und `CLIENT_ID`, `CLIENT_SECRET` und die eigene numerische GitHub-ID in `SECURITY_ADMINS` eintragen. Die ID steht unter `https://api.github.com/users/<login>`.
3. Anwendung starten:

   ```bash
   docker compose up --build
   ```

Die Anwendung läuft dann unter <http://localhost:8080>. Als Admin legst du die ersten Betreuenden an.

Für die Entwicklung reicht die Datenbank im Container. Die Anwendung selbst braucht dann Java 21:

```bash
docker compose up -d database
CLIENT_ID=... CLIENT_SECRET=... SECURITY_ADMINS=... ./gradlew bootRun
```

## Testen

```bash
./gradlew build
```

Das führt alle Tests, die Architekturregeln und SpotBugs aus. Docker muss laufen, weil die Integrationstests eine PostgreSQL-Datenbank im Container starten.
