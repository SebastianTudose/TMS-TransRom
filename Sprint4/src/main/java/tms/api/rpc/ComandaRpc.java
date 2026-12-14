package tms.api.rpc;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tms.api.ActorResolver;
import tms.api.dto.ComandaRequest;
import tms.api.dto.LinieRequest;
import tms.api.exception.ResursaNegasitaException;
import tms.appservices.workflow.ComandaWorkflowService;
import tms.domain.model.entity.ComandaTransport;
import tms.domain.model.entity.LinieComanda;
import tms.infrastructure.factory.ComandaTransportFactory;
import tms.infrastructure.repository.ComandaTransportRepository;

/**
 * REST-RPC: ciclul de viață al comenzii (UC-02). Comanda se construiește prin fabrică (număr de comandă din secvență,
 * câmpuri calculate), apoi se trece prin {@link ComandaWorkflowService} (validări RB-xx, audit).
 */
@RestController
@RequestMapping("/api/comenzi")
public class ComandaRpc {

    @Autowired
    private ComandaWorkflowService workflow;
    @Autowired
    private ComandaTransportFactory fabrica;
    @Autowired
    private ComandaTransportRepository comenzi;
    @Autowired
    private ActorResolver actori;

    @PostMapping
    public ResponseEntity<ComandaTransport> creeaza(@RequestHeader(ActorResolver.ANTET) String actor, @RequestBody ComandaRequest c) {
        ComandaTransport comanda = fabrica.creeaza(c.clientId(), c.locatieIncarcare(), c.locatieDescarcare(),
                c.tarifAgreat(), c.dataLimitaLivrare(), linii(c.linii()));
        ComandaTransport salvata = workflow.creeazaComanda(actori.rezolva(actor), comanda);
        return ResponseEntity.created(URI.create("/tms/api/comenzi/" + salvata.getId())).body(salvata);
    }

    @PutMapping("/{id}")
    public ComandaTransport modifica(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id, @RequestBody ComandaRequest c) {
        ComandaTransport comanda = incarca(id);
        if (c.clientId() != null) comanda.setClientId(c.clientId());
        comanda.setLocatieIncarcare(c.locatieIncarcare());
        comanda.setLocatieDescarcare(c.locatieDescarcare());
        comanda.setTarifAgreat(c.tarifAgreat());
        comanda.setDataLimitaLivrare(c.dataLimitaLivrare());
        if (c.linii() != null) {
            new ArrayList<>(comanda.getLinii()).forEach(comanda::removeLinie);
            linii(c.linii()).forEach(comanda::addLinie);
        }
        return workflow.modificaComanda(actori.rezolva(actor), comanda);
    }

    @PostMapping("/{id}/anulare")
    public ComandaTransport anuleaza(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id) {
        return workflow.anuleazaComanda(actori.rezolva(actor), incarca(id));
    }

    private ComandaTransport incarca(Long id) {
        return comenzi.findCuLinii(id).orElseThrow(() -> new ResursaNegasitaException("Comanda", id));
    }

    private List<LinieComanda> linii(List<LinieRequest> cerute) {
        List<LinieComanda> rezultat = new ArrayList<>();
        if (cerute != null)
            for (LinieRequest l : cerute)
                rezultat.add(fabrica.creeazaLinie(l.descriereMarfa(), l.cantitate(), l.greutateUnitaraKg(), l.volumUnitarM3()));
        return rezultat;
    }
}
