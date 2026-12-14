# TMS – Transport Management System (DAM, Master SIAD, anul I, UAIC FEAA)

Aplicație **Spring Boot 3.4** (Java 17+), Spring Data JPA / Hibernate, **PostgreSQL** (teste: H2 în memorie), JUnit 5.

## Rulare
    docker compose up -d        # pornește PostgreSQL (baza, utilizatorul și parola: tms)
    mvn spring-boot:run         # pornește tms.TMSApp și serverul REST: http://localhost:8088/tms/api/...
    mvn test                    # 126 de teste (98 Sprint 2–3 + 28 REST Sprint 4), pe H2 în memorie – nu necesită PostgreSQL

Conexiunea la baza de date este în `src/main/resources/META-INF/persistence.xml` (unitatea `tmsPU`). Testele folosesc unitatea `tmsTestPU` din `src/test/resources/META-INF/persistence.xml`.

## Arhitectură (TD `refactorArch`)
- `domain.model` – entități, obiecte valoare, enumerări, excepții
- `infrastructure.factory` – fabrici de agregate (F)
- `infrastructure.repository` (+ `.jpa`) – repository-uri Spring Data și varianta bonus cu `EntityManager` (R)
- `infrastructure.persistence` – `AuditEntry`, `SecventaCod`, convertoare, listeneri (audit, RB-43/44/45, RB-33), configurare JPA/H2
- `services` – servicii de domeniu (validare, calcul, audit, secvențe de coduri)
- `appservices` – servicii de aplicație (workflow, administrare/autentificare, raportare)
- `api` (Sprint 4) – servicii REST: `api.resource` (resurse, GET prin repository), `api.rpc` (REST-RPC peste serviciile de workflow), `api.dto` (cereri), `api.exception` (`@RestControllerAdvice`), `api.config` (Open EntityManager In View), `ActorResolver`
- `tms.TMSApp` – punct de intrare și configurare (`@SpringBootApplication`); resurse în `src/main/resources`

## Servicii REST (Sprint 4)
Bază: `http://localhost:8088/tms/api`. Operațiile de scriere cer antetul `X-Utilizator: <email cont>` (Spring Security este opțional și nu e folosit); rolul se verifică în servicii (RB-39).

| Metodă și cale | Rol | Descriere |
|---|---|---|
| `POST /autentificare` | – | autentificare (`email`, `hashParola`) |
| `GET /clienti`, `/clienti/{id}`, `/clienti/cu-sold-debitor` | – | citire clienți |
| `POST /clienti`, `PUT /clienti/{id}` | ADMINISTRATOR | creare / modificare client |
| `GET /camioane`, `/camioane/{id}` | – | citire flotă |
| `POST /camioane`, `POST /camioane/{id}/service`, `/revenire-din-service` | ADMINISTRATOR | înregistrare, service |
| `GET /utilizatori`, `/utilizatori/{id}` | – | conturi (fără hash parolă) |
| `POST /utilizatori`, `/utilizatori/{id}/dezactivare`, `/reactivare` | ADMINISTRATOR | administrare conturi |
| `GET /comenzi`, `/comenzi/{id}`, `/comenzi/nr/{nr}` | – | citire comenzi cu linii |
| `POST /comenzi`, `PUT /comenzi/{id}`, `POST /comenzi/{id}/anulare` | DISPECER | ciclul de viață al comenzii |
| `GET /rute`, `/rute/{id}`, `/rute/{id}/cmr` | – | citire curse |
| `POST /rute`, `POST /rute/{id}/alocari`, `DELETE /rute/{id}/alocari/{comandaId}` | DISPECER | planificare, alocare |
| `POST /rute/{id}/pornire`, `/finalizare`, `PUT /rute/{id}/finalizare`, `DELETE /rute/{id}/finalizare`, `POST /rute/{id}/anulare` | DISPECER | execuția cursei |
| `GET /facturi`, `/facturi/{id}` | – | citire facturi |
| `POST /facturi`, `/facturi/{id}/incasare`, `/stornare` | CONTABIL | facturare |
| `GET /rapoarte/cursele-mele`, `/rapoarte/consum?inceput=&sfarsit=` | SOFER / ADMIN, CONTABIL | rapoarte |

Erori: 400 (JSON invalid), 401 (cont lipsă), 403 (rol/cont inactiv), 404 (inexistent), 409 (conflict), 422 (regulă de business RB-xx încălcată); corpul este un `ErrorResponse` JSON. Spring Data REST și Spring Security (opționale în cerință) nu sunt implementate.

## Structura repository-ului

| Cale | Conținut |
|---|---|
| `src/main/java` | Sprint 2 (domeniu) + Sprint 3 (persistență) |
| `src/test/java` | Teste JUnit 5 (126): validare, calcul, workflow, persistență, REST (`tms.api.RestApiTest`) |
| `docs/sprint1/` … `docs/sprint4/` | Documente Word și diagrame pe sprint |
| `docs/TMS_Ghid_Cod_Sursa*.docx` | Ghidul codului (Sprint 2 și completarea Sprint 3) |
| `docs/diagrame-surse/` | Surse editabile ale diagramelor |

Etichete Git sugerate: `sprint-1`, `sprint-2` (codul din arhiva `tms-domain.zip`), `sprint-3`, `sprint-4`.

> Notă: testele REST (Sprint 4) și migrarea la Spring Boot nu au fost rulate la predare (Maven Central inaccesibil în mediul de dezvoltare); rulați `mvn test` la prima utilizare. Testele de persistență din Sprint 3 nu au fost rulate pe Hibernate/H2 la momentul predării (Maven Central inaccesibil); rulați `mvn test` la prima utilizare.
