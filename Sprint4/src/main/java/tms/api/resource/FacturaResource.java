package tms.api.resource;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tms.api.exception.ResursaNegasitaException;
import tms.domain.model.entity.Factura;
import tms.infrastructure.repository.FacturaRepository;

/** Serviciu REST de tip resursă: facturile (agregat cu liniile de factură). */
@RestController
@RequestMapping("/api/facturi")
public class FacturaResource {

    @Autowired
    private FacturaRepository facturi;

    @GetMapping
    public List<Factura> toate(@RequestParam(required = false) Long clientId) {
        return clientId == null ? facturi.findAll() : facturi.findByClientId(clientId);
    }

    @GetMapping("/{id}")
    public Factura dupaId(@PathVariable Long id) {
        return facturi.findCuLinii(id).orElseThrow(() -> new ResursaNegasitaException("Factura", id));
    }
}
