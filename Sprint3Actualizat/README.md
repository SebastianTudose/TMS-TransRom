# TMS – Transport Management System (DAM, Master SIAD, anul I, UAIC FEAA)

Aplicație **Spring Boot 3.4** (Java 17+), Spring Data JPA / Hibernate, **PostgreSQL** (teste: H2 în memorie), JUnit 5.

## Rulare
    docker compose up -d        # pornește PostgreSQL (baza, utilizatorul și parola: tms)
    mvn spring-boot:run         # pornește tms.TMSApp
    mvn test                    # 98 de teste (@SpringBootTest, pe H2 în memorie – nu necesită PostgreSQL)

Conexiunea la baza de date este în `src/main/resources/META-INF/persistence.xml` (unitatea `tmsPU`). Testele folosesc unitatea `tmsTestPU` din `src/test/resources/META-INF/persistence.xml`.

## Arhitectură (TD `refactorArch`)
- `domain.model` – entități, obiecte valoare, enumerări, excepții
- `infrastructure.factory` – fabrici de agregate (F)
- `infrastructure.repository` (+ `.jpa`) – repository-uri Spring Data și varianta bonus cu `EntityManager` (R)
- `infrastructure.persistence` – `AuditEntry`, `SecventaCod`, convertoare, listeneri (audit, RB-43/44/45, RB-33)
- `services` – servicii de domeniu (validare, calcul, audit, secvențe de coduri)
- `appservices` – servicii de aplicație (workflow, administrare/autentificare, raportare)
- `tms.TMSApp` – punct de intrare și configurare (`@SpringBootApplication`): ceasul aplicației, `EntityManagerFactory` din `persistence.xml`, manager de tranzacții, activarea repository-urilor Spring Data
- `src/main/resources` – `application.properties` și `META-INF/persistence.xml` (unitatea `tmsPU`, PostgreSQL)

## Structura repository-ului

| Cale | Conținut                                                           |
|---|--------------------------------------------------------------------|
| `src/main/java` | Sprint 2 (domeniu) + Sprint 3 (persistență)                        |
| `src/test/java` | Teste SpringBootTest (98): validare, calcul, workflow, persistență |

Etichete Git sugerate: `sprint-1`, `sprint-2` (codul din arhiva `tms-domain.zip`), `sprint-3`.

## Configurare și teste
- Spring Boot nu citește singur `persistence.xml`. De aceea `TMSApp` exclude `DataSourceAutoConfiguration` și definește explicit `LocalEntityManagerFactoryBean` (unitatea se alege prin `tms.persistence.unit`), `JpaTransactionManager` și `@EnableJpaRepositories`.
- Lista de clase `<class>` este în **două** fișiere (`src/main` pentru `tmsPU`, `src/test` pentru `tmsTestPU`). La adăugarea unei entități, convertor sau obiect valoare JPA, se completează ambele.
- Testele folosesc `@SpringBootTest` (fără `@SpringJUnitConfig`), deci pornesc același context ca aplicația, cu `src/test/resources/application.properties` și baza H2 în memorie.
- Schema PostgreSQL se creează/actualizează la pornire (`hibernate.hbm2ddl.auto=update`); credențialele din `persistence.xml` sunt doar pentru dezvoltare.

> Notă: rulați `mvn test` la prima utilizare; verificarea pe PostgreSQL se face pornind aplicația (`docker compose up -d`, apoi `mvn spring-boot:run`).
