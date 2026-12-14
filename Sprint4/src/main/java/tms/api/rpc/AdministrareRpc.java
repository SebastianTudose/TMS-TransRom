package tms.api.rpc;

import java.net.URI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tms.api.ActorResolver;
import tms.api.exception.ResursaNegasitaException;
import tms.appservices.administrare.AdministrareService;
import tms.domain.model.entity.Camion;
import tms.domain.model.entity.Client;
import tms.domain.model.entity.Utilizator;
import tms.infrastructure.repository.ClientRepository;

/** REST-RPC: administrarea conturilor, clienților și flotei (UC-13, UC-14, UC-15) — rol ADMINISTRATOR. */
@RestController
@RequestMapping("/api")
public class AdministrareRpc {

    @Autowired
    private AdministrareService administrare;
    @Autowired
    private ActorResolver actori;
    @Autowired
    private ClientRepository clienti;

    // ------------------------------------------------------------ conturi (UC-13)
    @PostMapping("/utilizatori")
    public ResponseEntity<Utilizator> creeazaCont(@RequestHeader(ActorResolver.ANTET) String actor, @RequestBody Utilizator cont) {
        cont.setId(null);
        cont.setVersion(null);
        Utilizator salvat = administrare.creeazaCont(actori.rezolva(actor), cont);
        return ResponseEntity.created(URI.create("/tms/api/utilizatori/" + salvat.getId())).body(salvat);
    }

    @PostMapping("/utilizatori/{id}/dezactivare")
    public ResponseEntity<Void> dezactiveaza(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id) {
        administrare.dezactiveazaCont(actori.rezolva(actor), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/utilizatori/{id}/reactivare")
    public ResponseEntity<Void> reactiveaza(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id) {
        administrare.reactiveazaCont(actori.rezolva(actor), id);
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------------------------------ clienți (UC-14)
    @PostMapping("/clienti")
    public ResponseEntity<Client> creeazaClient(@RequestHeader(ActorResolver.ANTET) String actor, @RequestBody Client client) {
        client.setId(null);
        client.setVersion(null);
        Client salvat = administrare.creeazaClient(actori.rezolva(actor), client);
        return ResponseEntity.created(URI.create("/tms/api/clienti/" + salvat.getId())).body(salvat);
    }

    /** Actualizează datele comerciale ale clientului; soldul debitor nu se modifică din API. */
    @PutMapping("/clienti/{id}")
    public Client modificaClient(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id, @RequestBody Client date) {
        Client existent = clienti.findById(id).orElseThrow(() -> new ResursaNegasitaException("Clientul", id));
        existent.setDenumire(date.getDenumire());
        existent.setCodFiscal(date.getCodFiscal());
        existent.setContBancar(date.getContBancar());
        existent.setEmail(date.getEmail());
        existent.setTelefon(date.getTelefon());
        existent.setDiscountAcordat(date.getDiscountAcordat());
        existent.setMonedaFacturare(date.getMonedaFacturare());
        return administrare.modificaClient(actori.rezolva(actor), existent);
    }

    // ------------------------------------------------------------ flotă (UC-15)
    @PostMapping("/camioane")
    public ResponseEntity<Camion> inregistreazaCamion(@RequestHeader(ActorResolver.ANTET) String actor, @RequestBody Camion camion) {
        camion.setId(null);
        camion.setVersion(null);
        Camion salvat = administrare.inregistreazaCamion(actori.rezolva(actor), camion);
        return ResponseEntity.created(URI.create("/tms/api/camioane/" + salvat.getId())).body(salvat);
    }

    @PostMapping("/camioane/{id}/service")
    public ResponseEntity<Void> trimiteInService(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id) {
        administrare.trimiteInService(actori.rezolva(actor), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/camioane/{id}/revenire-din-service")
    public ResponseEntity<Void> revineDinService(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id) {
        administrare.revineDinService(actori.rezolva(actor), id);
        return ResponseEntity.noContent().build();
    }
}
