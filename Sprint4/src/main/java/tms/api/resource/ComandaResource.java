package tms.api.resource;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tms.api.exception.ResursaNegasitaException;
import tms.domain.model.entity.ComandaTransport;
import tms.domain.model.enums.StatusComanda;
import tms.infrastructure.repository.ComandaTransportRepository;

/** Serviciu REST de tip resursă: comenzile de transport (agregat cu liniile de marfă în același JSON). */
@RestController
@RequestMapping("/api/comenzi")
public class ComandaResource {

    @Autowired
    private ComandaTransportRepository comenzi;

    @GetMapping
    public List<ComandaTransport> toate(@RequestParam(required = false) StatusComanda status) {
        return status == null ? comenzi.findAll() : comenzi.findByStatus(status);
    }

    @GetMapping("/{id}")
    public ComandaTransport dupaId(@PathVariable Long id) {
        return comenzi.findCuLinii(id).orElseThrow(() -> new ResursaNegasitaException("Comanda", id));
    }

    @GetMapping("/nr/{nrComanda}")
    public ComandaTransport dupaNumar(@PathVariable String nrComanda) {
        return comenzi.findByNrComanda(nrComanda).orElseThrow(() -> new ResursaNegasitaException("Comanda", nrComanda));
    }
}
