# Pizza – Leitanwendung „Java, Maven und Spring Update“

## Worum es geht

Diese Anwendung ist die Leitanwendung der Schulung „Java, Maven und Spring Update“. An den Tagen 1 bis 3 modernisiert die Gruppe sie Schritt für Schritt – jeder Schritt wird wie ein Merge Request besprochen.

Der Stand in diesem Repository ist **absichtlich veraltet**: Java 11 als Sprachniveau, Spring Boot 2.7, Spring Security 5.7 im alten Stil, `javax.*`, springdoc 1.x und ein klassischer Maven-3-Multi-Modul-Build. Die Schwachstellen sind gezielt eingebaut und in [doc/PAIN-POINTS.md](doc/PAIN-POINTS.md) beschrieben – mit Fundstelle, Vorführ-Befehl und dem neuen Feature, das sie später löst. Ziel ist Java 25, Maven 4 und Spring Boot 4.

Fachlich ist es ein Pizza-Lieferdienst: Produkte, Kunden, Bestellungen, Preisregeln (Rabatte, kostenlose Lieferung) und Lieferzeitschätzung, erreichbar über REST, GraphQL, eine Thymeleaf-Seite und einen Datei-Import.

## Technik

| Bereich     | Stand                                                                                                                       |
|-------------|-----------------------------------------------------------------------------------------------------------------------------|
| Java        | Sprachniveau 21 (`maven.compiler.release=21`), gebaut und getestet mit JDK 25; Ausgangsstand war Sprachniveau 11 mit JDK 17 |
| Build       | Maven 4.0.0-rc-7 über den Maven Wrapper, Multi-Modul, POM-Modell 4.1.0                                                      |
| Spring Boot | 2.7.18 (`spring-boot-starter-parent`)                                                                                       |
| Persistenz  | Spring Data JPA, Hibernate 5.6, H2 in-memory, `schema.sql`                                                                  |
| Web         | Spring MVC (REST), Thymeleaf, Spring for GraphQL 1.0, springdoc-openapi-ui 1.8.0                                            |
| Sicherheit  | Spring Security 5.7 mit `WebSecurityConfigurerAdapter` und `antMatchers`, HTTP Basic                                        |
| Sonstiges   | Spring Integration (Datei-Import), Actuator, Bean Validation (`javax.validation`)                                           |

## Module

| Modul                   | Inhalt                                                                                                                                                                              |
|-------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `pizza-parent` (Wurzel) | Eltern-POM im Modell 4.1.0: Version als `${revision}`, `dependencyManagement` für Fremdbibliotheken, `pluginManagement`, die vererbte antrun-Ausführung `print-build-info`          |
| `pizza-common`          | gemeinsamer, Framework-armer Code: `ManagedException`, `ExceptionDto`, die Annotation `@LogExecutionTime` mit `LoggingAspect` (Pakete `pizza.common.*`)                             |
| `pizza-bom`             | BOM (`<packaging>bom</packaging>`) mit den Versionen von `pizza-common` und `pizza-importer` für Projekte, die sie nutzen                                                           |
| `pizza-importer`        | CSV-Import für Produkte als Bibliothek: `ProductRequestData`, `ProductRequestDataCsvConverter` (jackson-dataformat-csv)                                                             |
| `pizza-app`             | die Spring-Boot-Anwendung mit der gesamten Fachlichkeit in **einem** Modul, nach Paketen geschnitten – Grundlage für Spring Modulith                                                |
| `pizza-delivery-api`    | gRPC-Vertrag des Lieferdienstes: `src/main/proto/dispatch.proto`, daraus generierte Stubs und Nachrichten, `DispatchHeaders` (Ausblick Tag 3)                                       |
| `pizza-delivery-service`| eigene Spring-Boot-Anwendung ohne Servlet-Container: gRPC-Server auf Port 9090, teilt Fahrer zu (Ausblick Tag 3)                                                                   |

Pakete in `pizza-app`: `product`, `customer`, `order`, `pricing`, `delivery`, `auth`, `security`, `web`, `integration`, `error`, `xtras` sowie im Wurzelpaket `PizzaApp`, `DataLoader`, `DataLoadRunner` und `LogicRunner`.

Unter `src/slides/` liegt Code für die Folien zu Tag 2: alles nach Java 21, was die Leitanwendung mit Spring Boot 2.7 noch nicht nutzen kann (Scoped Values, Structured Concurrency, Stream Gatherers, `_`, Markdown-Javadoc, Module Import Declarations, Compact Source Files, Flexible Constructor Bodies, primitive Typen in Patterns), und die Schnipsel für das Quiz. Es ist ein eigenes Maven-Projekt ohne Parent und ohne Spring, kein Subprojekt von `pizza-parent`, und braucht genau ein JDK 25: Preview-Features gehen nur mit dem Release des laufenden JDK. In IntelliJ `src/slides/pom.xml` mit „Add as Maven Project“ dazunehmen.

```bash
./mvnw -f src/slides/pom.xml compile
java --enable-preview -cp src/slides/target/classes slides.concurrency.DeliveryEstimates
java src/slides/java/OrderReport.java   # Compact Source File direkt aus dem Quelltext
```

## Bauen, testen, starten

Voraussetzung ist ein JDK 25. Das Sprachniveau bleibt 21, weil Spring Boot 2.7 (Spring Framework 5.3) Klassen mit `release` 25 nicht lesen kann.

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)   # macOS, sonst entsprechend

./mvnw verify                          # alle Module bauen und testen
./mvnw install                         # zusätzlich ins lokale Repository installieren
./mvnw -pl pizza-app spring-boot:run   # Anwendung starten (Port 8080)
```

Mit Maven 4 findet `./mvnw -pl pizza-app …` die Geschwister-Module `pizza-common` und `pizza-importer` im Projekt-Repository `.mvn/target/project-local-repo`, das jeder Build bis `package` füllt; `install` ist dafür nicht mehr nötig. `./mvnw clean` leert es, danach einmal `./mvnw package` ausführen oder `-am` angeben. Mit Maven 3 standen die Geschwister nur im lokalen Repository, ohne `./mvnw install` schlug `-pl` fehl.

Der Lieferzeit-Benchmark läuft ohne Spring:

```bash
./mvnw -q -pl pizza-app compile exec:java                      # 1.000 Bestellungen, 200 ms Latenz
./mvnw -q -pl pizza-app compile exec:java -Dexec.args="200 50" # 200 Bestellungen, 50 ms Latenz
```

## Lieferdienst per gRPC (Ausblick)

`pizza-delivery-service` ist eine zweite Spring-Boot-Anwendung mit Spring gRPC (Boot-Starter seit Boot 4.1). `pizza-app` ruft sie über einen generierten Blocking-Stub auf; Ziel und Deadline stehen in `application.properties` (`spring.grpc.client.channel.delivery.*`), die Korrelations-ID geht als Metadata `x-correlation-id` mit.

```bash
./mvnw package -DskipTests                            # einmal, füllt das Projekt-Repository
./mvnw -pl pizza-delivery-service spring-boot:run     # Terminal 1: gRPC auf Port 9090
./mvnw -pl pizza-app spring-boot:run                  # Terminal 2: Port 8080
curl -s -u '+49 123 456789:40302' -H 'Content-Type: application/json' \
    -d '{"itemQuantities": {"P-11": 3}}' localhost:8080/orders   # Bestellung 1 anlegen
curl -s -X POST -u admin:pwd -H 'X-Correlation-Id: demo-380' localhost:8080/delivery/1/dispatch
grpcurl -plaintext localhost:9090 list                # Reflection ist eingeschaltet
grpcurl -plaintext -H 'x-correlation-id: cli-1' -d '{"order_id": 1, "postal_code": "97070"}' \
    localhost:9090 pizza.dispatch.v1.DispatchService/AssignDriver
```

## Zugangsdaten

Alle Endpunkte außer den unten als „offen“ markierten verlangen HTTP Basic.

| Benutzer                           | Kennwort | Rolle           |
|------------------------------------|----------|-----------------|
| `admin`                            | `pwd`    | `ROLE_ADMIN`    |
| `+49 123 456789` (Enrico Pallazzo) | `40302`  | `ROLE_CUSTOMER` |
| `+1 77 551237` (Elizabeth Magie)   | `88776`  | `ROLE_CUSTOMER` |

Kunden melden sich mit ihrer Telefonnummer als Benutzername und ihrer Postleitzahl als Kennwort an. Die Beispieldaten legt `DataLoader.Sample` beim Start an (`app.data-loader=sample`, Alternativen `csv` und `none`).

## Wichtige Endpunkte

| Methode und Pfad                                           | Zugriff | Zweck                                                                       |
|------------------------------------------------------------|---------|-----------------------------------------------------------------------------|
| `GET /orders/greeting`                                     | offen   | Begrüßungstext                                                              |
| `GET /orders/offers`                                       | offen   | heutige Preisregeln als deutscher Text                                      |
| `GET /me`                                                  | offen   | angemeldeter Benutzer                                                       |
| `POST /orders`                                             | Kunde   | Bestellung aufgeben, Body `{"itemQuantities": {"P-11": 3}}`                 |
| `GET /customers/{id}/orders`                               | Kunde   | Bestellungen eines Kunden                                                   |
| `GET /customers/{id}/orders/latest`                        | Kunde   | letzte Bestellung eines Kunden                                              |
| `GET /products`, `GET /products/{id}`                      | Admin   | Produkte                                                                    |
| `PUT /products` (`text/csv`)                               | Admin   | alle Produkte per CSV ersetzen                                              |
| `GET /customers`, `GET /customers/{id}`, `POST /customers` | Admin   | Kunden                                                                      |
| `GET /orders`, `GET /orders/{id}/tracking`                 | Admin   | Bestellungen, Status mit Restzeit                                           |
| `GET /delivery/estimates`                                  | Admin   | Lieferzeitschätzung aller Bestellungen (Header `X-Correlation-Id` optional) |
| `POST /delivery/{orderId}/dispatch`                        | Admin   | Fahrer zuteilen per gRPC-Aufruf an `pizza-delivery-service` |
| `POST /graphql`                                            | Admin   | GraphQL: `products`, `orders`, `order(id)`                                  |
| `GET /web/products/{id}`                                   | Admin   | Produktseite (Thymeleaf)                                                    |
| `GET /swagger-ui.html`, `GET /v3/api-docs`                 | Admin   | OpenAPI (springdoc 1.x)                                                     |
| `GET /actuator/health`, `GET /actuator/info`               | Admin   | Actuator                                                                    |

Beispielaufrufe stehen in [requests.http](requests.http).

Bestellungen lassen sich auch als Datei aufgeben: eine JSON-Datei nach dem Muster von `pizza-app/data/template.json` als `pizza-app/data/order-<irgendwas>.json` ablegen. Spring Integration liest das Verzeichnis alle fünf Sekunden und löscht die Datei nach der Verarbeitung.

## Herkunft

Die Fachlichkeit stammt aus der Spring-Pizza-Schulungsanwendung (Stand Kapitel 180, Spring Boot 3.5, Java 17) und wurde für diese Schulung auf den Altstand zurückgebaut und um die Pakete `pricing` und `delivery` ergänzt.

## Copyright

Copyright https://www.codevibe.de – Thomas Auinger. Der Code ist für die Verwendung in einer Schulung von Codevibe oder einem Lizenznehmer bestimmt. Eine kommerzielle Weiterverwendung ganz oder in Teilen ist ohne Erlaubnis nicht gestattet.
