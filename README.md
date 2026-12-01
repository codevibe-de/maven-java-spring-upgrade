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
| `POST /graphql`                                            | Admin   | GraphQL: `products`, `orders`, `order(id)`                                  |
| `GET /web/products/{id}`                                   | Admin   | Produktseite (Thymeleaf)                                                    |
| `GET /swagger-ui.html`, `GET /v3/api-docs`                 | Admin   | OpenAPI (springdoc 1.x)                                                     |
| `GET /actuator/health`, `GET /actuator/info`               | Admin   | Actuator                                                                    |
| `POST /assistant`                                          | Kunde, Admin | Bestell-Assistent (Spring AI, Claude), Body `{"message": "…"}`         |
| `POST /mcp` (auch `GET`, `DELETE`)                         | Admin   | MCP-Server (Streamable HTTP) mit den Tools `search-products`, `order-status`, `current-offers` |

Beispielaufrufe stehen in [requests.http](requests.http).

Bestellungen lassen sich auch als Datei aufgeben: eine JSON-Datei nach dem Muster von `pizza-app/data/template.json` als `pizza-app/data/order-<irgendwas>.json` ablegen. Spring Integration liest das Verzeichnis alle fünf Sekunden und löscht die Datei nach der Verarbeitung.

## Spring AI und MCP (Ausblick)

Ab Branch `360_spring-ai-mcp_solution` enthält `pizza-app` Spring AI 2.1 (BOM `spring-ai-bom`, gebaut gegen Boot 4.2):

- **Bestell-Assistent** `POST /assistant` im Paket `assistant`: ein `ChatClient` mit System-Prompt und den `@Tool`-Methoden aus `AssistantTools` (Speisekarte, Angebote, Preis einer Bestellung, Lieferzeit). Alle Tools lesen nur; bestellen muss der Kunde selbst über `POST /orders`. Modell `claude-sonnet-5-5` (`spring.ai.anthropic.chat.model`).
- **MCP-Server** unter `/mcp` im Paket `mcp`: die `@McpTool`-Methoden aus `PizzaMcpTools`, Transport Streamable HTTP (`spring.ai.mcp.server.protocol=STREAMABLE`). Der Server braucht keinen API-Key.

Der API-Key kommt nur aus der Umgebung. Ohne Key startet die Anwendung, der MCP-Server läuft, nur der Assistent antwortet mit 503.

```bash
export ANTHROPIC_API_KEY=…                     # nur für den Assistenten
./mvnw -pl pizza-app spring-boot:run

curl -u '+49 123 456789:40302' -H 'Content-Type: application/json' \
     -d '{"message": "Was kosten zwei Capricciosa nach 40302, und wie lange dauert es?"}' \
     http://localhost:8080/assistant

# Claude Code an den MCP-Server anbinden (Basic Auth admin:pwd, nur für die Schulung)
claude mcp add --transport http pizza http://localhost:8080/mcp --header "Authorization: Basic YWRtaW46cHdk"
claude mcp list                                # zeigt, ob die Verbindung steht
```

In Claude Code heißen die Tools dann `mcp__pizza__search-products` usw. Den Handshake ohne Client zeigen die letzten Einträge in [requests.http](requests.http).

## Herkunft

Die Fachlichkeit stammt aus der Spring-Pizza-Schulungsanwendung (Stand Kapitel 180, Spring Boot 3.5, Java 17) und wurde für diese Schulung auf den Altstand zurückgebaut und um die Pakete `pricing` und `delivery` ergänzt.

## Copyright

Copyright https://www.codevibe.de – Thomas Auinger. Der Code ist für die Verwendung in einer Schulung von Codevibe oder einem Lizenznehmer bestimmt. Eine kommerzielle Weiterverwendung ganz oder in Teilen ist ohne Erlaubnis nicht gestattet.
