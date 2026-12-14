package tms.api;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import tms.domain.model.entity.*;
import tms.domain.model.vo.AdresaEmail;
import tms.infrastructure.repository.UtilizatorRepository;

/**
 * Teste JUnit pentru serviciile REST (Sprint 4). Aplicația pornește pe un port aleator, iar testele o apelează
 * ca un client extern, cu {@link RestTemplate}. Baza H2 este separată ({@code tmsRestPU}), pentru că cererile HTTP
 * fac commit real. Testele se execută în ordine, fiecare folosind datele create de cele anterioare.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "tms.persistence.unit=tmsRestPU")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RestApiTest {

    private static final String IBAN = "RO49AAAA1B31007593840000";

    @LocalServerPort int port;
    @Autowired RestTemplateBuilder builder;
    @Autowired UtilizatorRepository utilizatori;

    RestTemplate rest;
    String baza;
    static final String ADMIN = "admin@rest.ro", DISPECER = "dispecer@rest.ro", CONTABIL = "contabil@rest.ro";

    // identificatori creați pe parcurs
    Long clientId, camionId, soferId, comandaId, rutaId, facturaId;

    @BeforeAll
    void pregateste() {
        baza = "http://localhost:" + port + "/tms/api";
        rest = builder.build();
        cont(new Administrator(), ADMIN);
        cont(new Dispecer(), DISPECER);
        cont(new Contabil(), CONTABIL);
    }

    private void cont(Utilizator u, String email) {
        u.setNume("Test"); u.setPrenume("Rest"); u.setEmail(new AdresaEmail(email)); u.setHashParola("hash");
        utilizatori.save(u);
    }

    // ------------------------------------------------------------------ utilitare
    private HttpHeaders antete(String actor) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        if (actor != null) h.set("X-Utilizator", actor);
        return h;
    }

    private <T> ResponseEntity<T> apeleaza(HttpMethod metoda, String cale, String actor, Object corp, Class<T> tip) {
        return rest.exchange(baza + cale, metoda, new HttpEntity<>(corp, antete(actor)), tip);
    }

    private JsonNode json(HttpMethod metoda, String cale, String actor, Object corp) {
        ResponseEntity<JsonNode> r = apeleaza(metoda, cale, actor, corp, JsonNode.class);
        return r.getBody();
    }

    private HttpStatusCode cod(HttpMethod metoda, String cale, String actor, Object corp) {
        try {
            return apeleaza(metoda, cale, actor, corp, JsonNode.class).getStatusCode();
        } catch (HttpClientErrorException e) {
            return e.getStatusCode();
        }
    }

    private static Map<String, Object> locatie(String tara, String localitate) {
        return Map.of("tara", tara, "localitate", localitate, "adresa", "Str. Test 1");
    }

    // ------------------------------------------------------------------ autentificare și acces
    @Test @Order(1)
    void autentificareaReturneazaContulFaraHashParola() {
        JsonNode cont = json(HttpMethod.POST, "/autentificare", null, Map.of("email", ADMIN, "hashParola", "hash"));
        assertEquals("ADMINISTRATOR", cont.get("rol").asText());
        assertEquals(ADMIN, cont.get("email").asText());           // AdresaEmail se serializează ca simplu șir
        assertFalse(cont.has("hashParola"), "hash-ul parolei nu trebuie expus");
    }

    @Test @Order(2)
    void cerereaFaraAntetUtilizatorEste401() {
        assertEquals(HttpStatus.UNAUTHORIZED, cod(HttpMethod.POST, "/clienti", null, Map.of("denumire", "X")));
    }

    @Test @Order(3)
    void rolulGresitEste403() {
        Map<String, Object> client = Map.of("denumire", "Gamma SRL", "codFiscal", "RO90000009", "contBancar", IBAN,
                "discountAcordat", 0, "monedaFacturare", "EUR");
        assertEquals(HttpStatus.FORBIDDEN, cod(HttpMethod.POST, "/clienti", DISPECER, client));
    }

    // ------------------------------------------------------------------ clienți și camioane (resurse)
    @Test @Order(10)
    void creeazaClientul() {
        Map<String, Object> client = Map.of("denumire", "Alfa Logistic SRL", "codFiscal", "RO90000001", "contBancar", IBAN,
                "email", "contact@alfa.ro", "discountAcordat", 10, "monedaFacturare", "EUR");
        ResponseEntity<JsonNode> r = apeleaza(HttpMethod.POST, "/clienti", ADMIN, client, JsonNode.class);
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        assertNotNull(r.getHeaders().getLocation());
        clientId = r.getBody().get("id").asLong();
        assertEquals(IBAN, r.getBody().get("contBancar").asText());
        assertEquals("EUR", r.getBody().get("monedaFacturare").asText());
        assertTrue(r.getBody().has("dateCreated"), "câmpurile de audit sunt expuse în citire");
    }

    @Test @Order(11)
    void citesteClientulDupaId() {
        JsonNode client = json(HttpMethod.GET, "/clienti/" + clientId, null, null);
        assertEquals("Alfa Logistic SRL", client.get("denumire").asText());
        assertEquals("contact@alfa.ro", client.get("email").asText());
    }

    @Test @Order(12)
    void codFiscalDuplicatEste422() {
        Map<String, Object> client = Map.of("denumire", "Duplicat SRL", "codFiscal", "RO90000001", "contBancar", IBAN,
                "discountAcordat", 0, "monedaFacturare", "EUR");
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cod(HttpMethod.POST, "/clienti", ADMIN, client));
    }

    @Test @Order(13)
    void modificaClientul() {
        Map<String, Object> client = Map.of("denumire", "Alfa Logistic SRL", "codFiscal", "RO90000001", "contBancar", IBAN,
                "discountAcordat", 15, "monedaFacturare", "EUR");
        JsonNode modificat = json(HttpMethod.PUT, "/clienti/" + clientId, ADMIN, client);
        assertEquals(0, new BigDecimal("15").compareTo(modificat.get("discountAcordat").decimalValue()));
    }

    @Test @Order(14)
    void clientInexistentEste404() {
        assertEquals(HttpStatus.NOT_FOUND, cod(HttpMethod.GET, "/clienti/999999", null, null));
    }

    @Test @Order(15)
    void listaClientilorContineClientulCreat() {
        JsonNode lista = json(HttpMethod.GET, "/clienti?denumire=alfa", null, null);
        assertTrue(lista.isArray());
        assertEquals(1, lista.size());
    }

    @Test @Order(20)
    void inregistreazaCamionul() {
        Map<String, Object> camion = Map.of("nrInmatriculare", "IS77RST", "marca", "Volvo", "model", "FH16",
                "anFabricatie", 2020, "capacitateKg", 20000);
        ResponseEntity<JsonNode> r = apeleaza(HttpMethod.POST, "/camioane", ADMIN, camion, JsonNode.class);
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        camionId = r.getBody().get("id").asLong();
        assertEquals("IS77RST", r.getBody().get("nrInmatriculare").asText());
        assertEquals("DISPONIBIL", r.getBody().get("statusTehnic").asText());
    }

    @Test @Order(21)
    void numarDeInmatriculareDuplicatEste422() {
        Map<String, Object> camion = Map.of("nrInmatriculare", "IS77RST", "capacitateKg", 1000);
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cod(HttpMethod.POST, "/camioane", ADMIN, camion));
    }

    @Test @Order(22)
    void creeazaSoferul() {
        Map<String, Object> sofer = Map.of("rol", "SOFER", "nume", "Ionescu", "prenume", "Vasile", "email", "sofer@rest.ro",
                "hashParola", "hash", "seriePermis", "B1234567",
                "dataExpirarePermis", LocalDate.now().plusYears(2).toString(), "telefon", "0740123456");
        ResponseEntity<JsonNode> r = apeleaza(HttpMethod.POST, "/utilizatori", ADMIN, sofer, JsonNode.class);
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        soferId = r.getBody().get("id").asLong();
        assertEquals("SOFER", r.getBody().get("rol").asText());
        assertEquals("B1234567", r.getBody().get("seriePermis").asText());
    }

    // ------------------------------------------------------------------ comenzi (agregat cu linii)
    private Map<String, Object> cerereComanda(String tarif) {
        return Map.of("clientId", clientId, "locatieIncarcare", locatie("RO", "Iași"), "locatieDescarcare", locatie("DE", "München"),
                "tarifAgreat", Map.of("valoare", tarif, "moneda", "EUR"),
                "dataLimitaLivrare", LocalDate.now().plusDays(10).toString(),
                "linii", List.of(Map.of("descriereMarfa", "Paleți", "cantitate", 10, "greutateUnitaraKg", 120.5, "volumUnitarM3", 0.8)));
    }

    @Test @Order(30)
    void creeazaComandaCuLinii() {
        ResponseEntity<JsonNode> r = apeleaza(HttpMethod.POST, "/comenzi", DISPECER, cerereComanda("1000.00"), JsonNode.class);
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        JsonNode c = r.getBody();
        comandaId = c.get("id").asLong();
        assertTrue(c.get("nrComanda").asText().startsWith("CMD"));
        assertEquals("NOUA", c.get("status").asText());
        assertEquals(1, c.get("linii").size());
        assertFalse(c.get("linii").get(0).has("comanda"), "referința inversă nu se serializează (@JsonBackReference)");
        assertEquals(0, new BigDecimal("1205").compareTo(c.get("linii").get(0).get("greutateTotalaKg").decimalValue()));
        assertEquals("München", c.get("locatieDescarcare").get("localitate").asText());
    }

    @Test @Order(31)
    void comandaSeCitesteCuLiniileEi() {
        JsonNode c = json(HttpMethod.GET, "/comenzi/" + comandaId, null, null);
        assertEquals(1, c.get("linii").size());
        assertEquals("EUR", c.get("tarifAgreat").get("moneda").asText());
        assertEquals(1, json(HttpMethod.GET, "/comenzi?status=NOUA", null, null).size());
    }

    @Test @Order(32)
    void modificaComanda() {
        JsonNode c = json(HttpMethod.PUT, "/comenzi/" + comandaId, DISPECER, cerereComanda("1100.00"));
        assertEquals(0, new BigDecimal("1100").compareTo(c.get("tarifAgreat").get("valoare").decimalValue()));
        assertEquals(1, c.get("linii").size());
    }

    @Test @Order(33)
    void comandaFaraLiniiEste422() {
        Map<String, Object> cerere = Map.of("clientId", clientId, "locatieIncarcare", locatie("RO", "Iași"),
                "locatieDescarcare", locatie("DE", "München"), "tarifAgreat", Map.of("valoare", "10", "moneda", "EUR"),
                "linii", List.of());
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cod(HttpMethod.POST, "/comenzi", DISPECER, cerere));
    }

    // ------------------------------------------------------------------ cursă
    @Test @Order(40)
    void planificaCursaSiAlocaComanda() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withNano(0);
        Map<String, Object> cerere = Map.of("camionId", camionId, "soferId", soferId,
                "locatiePlecare", locatie("RO", "Iași"), "locatieDestinatie", locatie("DE", "München"),
                "intervalPlanificat", Map.of("inceput", start.toString(), "sfarsit", start.plusDays(2).toString()));
        ResponseEntity<JsonNode> r = apeleaza(HttpMethod.POST, "/rute", DISPECER, cerere, JsonNode.class);
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        rutaId = r.getBody().get("id").asLong();
        assertEquals("PLANIFICATA", r.getBody().get("status").asText());

        ResponseEntity<JsonNode> cmr = apeleaza(HttpMethod.POST, "/rute/" + rutaId + "/alocari", DISPECER,
                Map.of("comandaId", comandaId), JsonNode.class);
        assertEquals(HttpStatus.CREATED, cmr.getStatusCode());
        assertEquals(comandaId, cmr.getBody().get("comandaId").asLong());

        JsonNode ruta = json(HttpMethod.GET, "/rute/" + rutaId, null, null);
        assertEquals(1, ruta.get("alocari").size());
        assertEquals("PLANIFICATA", json(HttpMethod.GET, "/comenzi/" + comandaId, null, null).get("status").asText());
    }

    @Test @Order(41)
    void pornesteSiFinalizeazaCursa() {
        JsonNode pornita = json(HttpMethod.POST, "/rute/" + rutaId + "/pornire", DISPECER, Map.of("kmPlecare", 120000));
        assertEquals("IN_TRANZIT", pornita.get("status").asText());
        assertEquals(0, new BigDecimal("120000").compareTo(pornita.get("foaieParcurs").get("kmPlecare").decimalValue()));

        JsonNode finalizata = json(HttpMethod.POST, "/rute/" + rutaId + "/finalizare", DISPECER,
                Map.of("kmSosire", 120350, "consumLitri", 52.0, "pretPerLitru", Map.of("valoare", "7.85", "moneda", "RON")));
        assertEquals("FINALIZATA", finalizata.get("status").asText());
        assertNotNull(finalizata.get("costCombustibil"));
        assertEquals("RON", finalizata.get("costCombustibil").get("costTotal").get("moneda").asText());
        assertFalse(finalizata.get("foaieParcurs").has("ruta"), "referința inversă nu se serializează");
    }

    @Test @Order(42)
    void pornireaUneiCurseFinalizateEste422() {
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cod(HttpMethod.POST, "/rute/" + rutaId + "/pornire", DISPECER,
                Map.of("kmPlecare", 1)));
    }

    @Test @Order(43)
    void centralizatorulDeConsumEsteAccesibilContabilului() {
        String inceput = LocalDateTime.now().minusDays(30).withNano(0).toString();
        String sfarsit = LocalDateTime.now().plusDays(30).withNano(0).toString();
        JsonNode raport = json(HttpMethod.GET, "/rapoarte/consum?inceput=" + inceput + "&sfarsit=" + sfarsit, CONTABIL, null);
        assertNotNull(raport.get("grupuri"));
        assertEquals(HttpStatus.FORBIDDEN, cod(HttpMethod.GET, "/rapoarte/consum?inceput=" + inceput + "&sfarsit=" + sfarsit, DISPECER, null));
    }

    // ------------------------------------------------------------------ facturare
    @Test @Order(44)
    void emiteFacturaPentruComandaLivrata() {
        assertEquals("LIVRATA", json(HttpMethod.GET, "/comenzi/" + comandaId, null, null).get("status").asText());
        ResponseEntity<JsonNode> r = apeleaza(HttpMethod.POST, "/facturi", CONTABIL,
                Map.of("clientId", clientId, "comenziIds", List.of(comandaId), "dataScadenta", LocalDate.now().plusDays(30).toString()),
                JsonNode.class);
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        JsonNode f = r.getBody();
        facturaId = f.get("id").asLong();
        assertEquals("EMISA", f.get("status").asText());
        assertEquals(1, f.get("linii").size());
        assertFalse(f.get("linii").get(0).has("factura"), "referința inversă nu se serializează");
        assertEquals(0, new BigDecimal("935").compareTo(f.get("valoareTotala").get("valoare").decimalValue()));   // 1100 - 15%
        assertEquals("FACTURATA", json(HttpMethod.GET, "/comenzi/" + comandaId, null, null).get("status").asText());
    }

    @Test @Order(45)
    void incaseazaFactura() {
        JsonNode f = json(HttpMethod.POST, "/facturi/" + facturaId + "/incasare", CONTABIL, null);
        assertEquals("INCASATA", f.get("status").asText());
        assertEquals(1, json(HttpMethod.GET, "/facturi?clientId=" + clientId, null, null).size());
    }

    @Test @Order(46)
    void dispecerulNuPoateEmiteFacturi() {
        assertEquals(HttpStatus.FORBIDDEN, cod(HttpMethod.POST, "/facturi", DISPECER,
                Map.of("clientId", clientId, "comenziIds", List.of(comandaId), "dataScadenta", LocalDate.now().plusDays(30).toString())));
    }

    // ------------------------------------------------------------------ cleanup de tranziții pe comandă
    @Test @Order(50)
    void comandaAlocataNuMaiPoateFiAnulata() {
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cod(HttpMethod.POST, "/comenzi/" + comandaId + "/anulare", DISPECER, null));
    }

    @Test @Order(51)
    void anuleazaOComandaNoua() {
        JsonNode noua = json(HttpMethod.POST, "/comenzi", DISPECER, cerereComanda("300.00"));
        JsonNode anulata = json(HttpMethod.POST, "/comenzi/" + noua.get("id").asLong() + "/anulare", DISPECER, null);
        assertEquals("ANULATA", anulata.get("status").asText());
    }

    @Test @Order(60)
    void dezactiveazaSiReactiveazaUnCont() {
        assertEquals(HttpStatus.NO_CONTENT, cod(HttpMethod.POST, "/utilizatori/" + soferId + "/dezactivare", ADMIN, null));
        assertFalse(json(HttpMethod.GET, "/utilizatori/" + soferId, null, null).get("activ").asBoolean());
        assertEquals(HttpStatus.NO_CONTENT, cod(HttpMethod.POST, "/utilizatori/" + soferId + "/reactivare", ADMIN, null));
        assertTrue(json(HttpMethod.GET, "/utilizatori/" + soferId, null, null).get("activ").asBoolean());
    }

    @Test @Order(61)
    void autentificareaCuParolaGresitaEste403() {
        assertEquals(HttpStatus.FORBIDDEN, cod(HttpMethod.POST, "/autentificare", null, Map.of("email", ADMIN, "hashParola", "gresit")));
    }

    @Test @Order(62)
    void jsonMalformatEste400() {
        HttpHeaders h = antete(ADMIN);
        HttpClientErrorException ex = assertThrows(HttpClientErrorException.class,
                () -> rest.exchange(baza + "/clienti", HttpMethod.POST, new HttpEntity<>("{nu e json", h), String.class));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
}
