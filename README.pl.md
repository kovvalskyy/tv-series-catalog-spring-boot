# Katalog seriali

[English](README.md)

Aplikacja webowa w Spring Boot do zarządzania katalogiem seriali i ich datami premier. Widoki przeglądarkowe oraz REST API w formacie JSON korzystają z tego samego repozytorium JPA i bazy HSQLDB.

![Widok katalogu demo z datami premier, liczbą sezonów, statusem obejrzenia oraz przyciskami dodawania, edycji i usuwania seriali](docs/screenshots/catalog.png)

## Kontekst i wkład

Projekt uczelniany z zakresu tworzenia aplikacji webowych w Javie. W ramach projektu zaimplementowano REST API, formularze Thymeleaf oraz mapowanie JPA łączące serial z rekordem premiery.

## Co robi aplikacja

- Wyświetla katalog oraz pozwala dodawać, edytować i usuwać seriale w polskojęzycznym interfejsie.
- Zapisuje tytuł, gatunek, datę premiery, liczbę sezonów i informację o obejrzeniu serialu.
- Stosuje te same reguły walidacji w formularzach i API, w tym dla daty premiery i liczby sezonów.
- Udostępnia ten sam katalog przez `/api/serials`. Błędy walidacji zwracają `400` z informacją o polach wymagających poprawy, a nieistniejący identyfikator zwraca `404`.

## Technologie

- **Java 21 i Spring Boot** uruchamiają aplikację. **Spring MVC** obsługuje widoki HTML i REST API.
- **Thymeleaf** renderuje katalog i formularze. **Jakarta Bean Validation** sprawdza dane formularzy.
- **JPA, Hibernate i HSQLDB** zapisują seriale i daty premier w dwóch tabelach. Relacja jeden do jednego korzysta z `@MapsId`, dzięki czemu rekord premiery ma ten sam identyfikator co serial.
- **Gradle Wrapper** buduje projekt i uruchamia testy **JUnit**.

## Uruchomienie lokalne

Zainstaluj JDK 21. Przy pierwszym uruchomieniu potrzebny jest internet, aby pobrać Gradle i zależności aplikacji. Polecenia wykonaj z głównego katalogu repozytorium. Profil `demo` uruchamia wbudowaną bazę HSQLDB i wczytuje przykładowe rekordy.

**Windows (PowerShell)**

```powershell
.\gradlew.bat bootRun '--args=--spring.profiles.active=demo'
```

**Linux i macOS**

```sh
sh ./gradlew bootRun --args='--spring.profiles.active=demo'
```

Otwórz [katalog](http://localhost:8080/serials) albo [API w formacie JSON](http://localhost:8080/api/serials). Baza demo przechowuje dane w pamięci na czas działania aplikacji.

### Osobny serwer bazy danych

W systemie Linux albo macOS uruchom w pierwszym terminalu `sh ./db/runHSQLDBServer.sh`. W systemie Windows użyj poniższego polecenia.

```powershell
java -cp .\db\hsqldb.jar org.hsqldb.server.Server --database.0 mem:mydb --dbname.0 workdb
```

Zostaw bazę włączoną i uruchom aplikację poleceniem `.\gradlew.bat bootRun` w systemie Windows albo `sh ./gradlew bootRun` w systemie Linux lub macOS. W tej konfiguracji dane pozostają w pamięci do zatrzymania serwera bazy.

## Scenariusz demo

1. Otwórz `/serials` i wybierz **Dodaj serial**.
2. Podaj przyszłą datę premiery albo wpisz `0` w polu liczby sezonów. Sprawdź komunikat walidacji, popraw wartość i zapisz serial.
3. Wybierz **Edytuj** i zmień informację o obejrzeniu serialu. Otwórz `/api/serials`, aby zobaczyć ten sam wpis w JSON.
4. Wybierz **Usuń** i potwierdź usunięcie. Wpis zniknie z widoku i odpowiedzi API.

## Testy

Uruchom `.\gradlew.bat test` w PowerShell lub `sh ./gradlew test` w systemie Linux albo macOS. Testy integracyjne Spring Boot sprawdzają REST API i formularz z użyciem wbudowanej bazy HSQLDB. Obejmują zapis, odczyt, zmianę daty premiery, usuwanie obu powiązanych rekordów, odpowiedzi `404` i odrzucanie niepoprawnych danych bez zmian w bazie.

Dwie kolekcje Postmana pozwalają sprawdzić [endpointy REST](src/test/resources/rest-api-seriale.postman_collection.json) i [żądania formularzy HTML](src/test/resources/Seriale-formularze.postman_collection.json) na uruchomionej aplikacji.
