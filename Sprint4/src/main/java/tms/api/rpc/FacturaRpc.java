package tms.api.rpc;

import java.net.URI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tms.api.ActorResolver;
import tms.api.dto.FacturaRequest;
import tms.api.exception.ResursaNegasitaException;
import tms.appservices.workflow.FacturareWorkflowService;
import tms.domain.model.entity.Factura;
import tms.infrastructure.repository.FacturaRepository;

/** REST-RPC: facturarea — emitere, încasare, stornare (UC-11, UC-12). */
@RestController
@RequestMapping("/api/facturi")
public class FacturaRpc {

    @Autowired
    private FacturareWorkflowService workflow;
    @Autowired
    private FacturaRepository facturi;
    @Autowired
    private ActorResolver actori;

    @PostMapping
    public ResponseEntity<Factura> emite(@RequestHeader(ActorResolver.ANTET) String actor, @RequestBody FacturaRequest f) {
        Factura factura = workflow.emiteFactura(actori.rezolva(actor), f.clientId(), f.comenziIds(), f.dataScadenta());
        return ResponseEntity.created(URI.create("/tms/api/facturi/" + factura.getId())).body(factura);
    }

    @PostMapping("/{id}/incasare")
    public Factura incaseaza(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id) {
        Factura factura = incarca(id);
        workflow.incaseaza(actori.rezolva(actor), factura);
        return factura;
    }

    @PostMapping("/{id}/stornare")
    public Factura storneaza(@RequestHeader(ActorResolver.ANTET) String actor, @PathVariable Long id) {
        Factura factura = incarca(id);
        workflow.storneaza(actori.rezolva(actor), factura);
        return factura;
    }

    private Factura incarca(Long id) { return facturi.findCuLinii(id).orElseThrow(() -> new ResursaNegasitaException("Factura", id)); }
}
