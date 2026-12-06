# TV Series Catalog

[Polski](README.pl.md)

A Spring Boot web app for managing TV series and premiere dates. The browser interface and JSON REST API use the same JPA repository and HSQLDB database.

![Demo catalog showing premiere dates, seasons, watched status, and controls for adding, editing, and deleting series](docs/screenshots/catalog.png)

## Context and contribution

University coursework project on Java web development. The author implemented the REST endpoints, Thymeleaf forms, and JPA mapping between a series and its premiere record.

## Features

- List, add, edit, and delete series from the Polish-language web interface.
- Record the title, genre, premiere date, number of seasons, and watched status.
- Apply the same input rules to forms and API requests, including the premiere date and season count.
- Manage the same catalog through `/api/serials`. Validation failures return `400` with field errors, and unknown series IDs return `404`.

## Technology

- **Java 21 and Spring Boot** run the application. **Spring MVC** serves the HTML views and REST API.
- **Thymeleaf** renders the catalog and forms. **Jakarta Bean Validation** checks form input.
- **JPA, Hibernate, and HSQLDB** store series and premiere dates in two tables. The one-to-one relationship uses `@MapsId` so the premiere record shares the series ID.
- **Gradle Wrapper** builds the project and runs the **JUnit** test suite.

## Run locally

Install JDK 21. The first run requires internet access to download Gradle and the application dependencies. Run the commands from the repository root. The `demo` profile starts an embedded HSQLDB database and loads sample records.

**Windows (PowerShell)**

```powershell
.\gradlew.bat bootRun '--args=--spring.profiles.active=demo'
```

**Linux and macOS**

```sh
sh ./gradlew bootRun --args='--spring.profiles.active=demo'
```

Open the [catalog](http://localhost:8080/serials) or the [JSON API](http://localhost:8080/api/serials). The demo database stores data in memory for the lifetime of the app.

### Separate database server

On Linux or macOS, run `sh ./db/runHSQLDBServer.sh` in one terminal. On Windows, use the following command.

```powershell
java -cp .\db\hsqldb.jar org.hsqldb.server.Server --database.0 mem:mydb --dbname.0 workdb
```

Leave the database running and start the app with `.\gradlew.bat bootRun` on Windows or `sh ./gradlew bootRun` on Linux or macOS. This configuration stores data in memory until the database server stops.

## Demo walkthrough

1. Open `/serials` and choose **Dodaj serial** to add a series.
2. Enter a premiere date in the future or a season count of `0` to see the form validation. Correct the value and save the entry.
3. Use **Edytuj** to update the watched status, then check `/api/serials` to see the same entry in JSON.
4. Choose **Usuń** and confirm the deletion. The entry disappears from both the page and the API response.

## Tests

Run `.\gradlew.bat test` in PowerShell or `sh ./gradlew test` on Linux or macOS. The Spring Boot integration tests exercise the REST API and HTML form with an embedded HSQLDB database. They check creation, reads, changes to the premiere date, deletion of both related records, `404` responses, and validation failures that leave the database unchanged.

Two Postman collections cover the [REST endpoints](src/test/resources/rest-api-seriale.postman_collection.json) and [HTML form requests](src/test/resources/Seriale-formularze.postman_collection.json) on the running application.
