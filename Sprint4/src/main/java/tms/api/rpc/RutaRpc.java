package tms.api.rpc;

import java.net.URI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tms.api.ActorResolver;
import tms.api.dto.AlocareRequest;
import tms.api.dto.FinalizareRequest;
import tms.api.dto.PornireRequest;
import tms.api.dto.RutaRequest;
import tms.api.exception.ResursaNegasitaException;
import tms.appservices.workflow.RutaWorkflowService;
import tms.domain.model.entity.*;
import tms.infrastructure.factory.RutaFactory;
import tms.infrastructure.repository.*;

/** REST-RPC: fluxul cursei — planificare, alocare, pornire, finalizare, corectare, anulare (UC-03 … UC-09). */
@RestController
@RequestMapping("/api/rute")
public class RutaRpc {

    @Autowired
    private RutaWorkflowService workflow;
    @Autowired
    private RutaFactory fabrica;
    @Autowired
    private RutaRepository rute;
    @Autowired
    private CamionRepository camioane;
    @Autowired
    private SoferRepository soferi;
    @Autowired
    private ComandaTransportRepository comenzi;
    @Autowired
    private ActorResolver actori;

    @PostMapping
    public ResponseEntity<Ruta> planifica(@RequestHeader(ActorResolver.ANTET) String actor, @RequestBody RutaRequest r) {
        Camion camion = camioane.findById(r.camionId()).orElseThrow(() -> new ResursaNegasitaException("Camionul", r.camionId()));
        Sofer sofer = soferi.findById(r.soferId()).orElseThrow(() -> new ResursaNegasitaException("Șoferul", r.soferId()));
        Ruta ruta = fabrica.creeaza(camion.getId(), sofer.getId(), r.locatiePlecare(), r.locatieDestinatie(), r.intervalPlanificat());
        Ruta salvata = workflow.planificaRuta(actori.rezolva(actor), ruta, camion, sofer);
        return ResponseEntity.created(URI.create("/tms/api/rute/" + salvata.getId())).body(salvata);
    }

    @PostMapping("/{id}/alocari")
    public ResponseEntity<Cmr> aloca(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id, @RequestBody AlocareRequest a) {
        Cmr cmr = workflow.alocaComanda(actori.rezolva(actor), ruta(id), comanda(a.comandaId()));
        return ResponseEntity.status(201).body(cmr);
    }

    @DeleteMapping("/{id}/alocari/{comandaId}")
    public ResponseEntity<Void> dealoca(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id, @PathVariable Long comandaId) {
        workflow.dealocaComanda(actori.rezolva(actor), ruta(id), comanda(comandaId));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/pornire")
    public Ruta porneste(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id, @RequestBody PornireRequest p) {
        Ruta ruta = ruta(id);
        workflow.pornesteRuta(actori.rezolva(actor), ruta, p.kmPlecare());
        return ruta;
    }

    @PostMapping("/{id}/finalizare")
    public Ruta finalizeaza(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id, @RequestBody FinalizareRequest f) {
        Ruta ruta = ruta(id);
        workflow.finalizeazaRuta(actori.rezolva(actor), ruta, f.kmSosire(), f.consumLitri(), f.pretPerLitru());
        return ruta;
    }

    @PutMapping("/{id}/finalizare")
    public Ruta corecteaza(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id, @RequestBody FinalizareRequest f) {
        Ruta ruta = ruta(id);
        workflow.corecteazaFinalizare(actori.rezolva(actor), ruta, f.kmSosire(), f.consumLitri(), f.pretPerLitru());
        return ruta;
    }

    @DeleteMapping("/{id}/finalizare")
    public Ruta anuleazaFinalizarea(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id) {
        Ruta ruta = ruta(id);
        workflow.anuleazaFinalizarea(actori.rezolva(actor), ruta);
        return ruta;
    }

    @PostMapping("/{id}/anulare")
    public Ruta anuleaza(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id) {
        Ruta ruta = ruta(id);
        workflow.anuleazaRuta(actori.rezolva(actor), ruta);
        return ruta;
    }

    private Ruta ruta(Long id) { return rute.findById(id).orElseThrow(() -> new ResursaNegasitaException("Cursa", id)); }

    private ComandaTransport comanda(Long id) { return comenzi.findCuLinii(id).orElseThrow(() -> new ResursaNegasitaException("Comanda", id)); }
}
