package tms.api.resource;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tms.api.exception.ResursaNegasitaException;
import tms.domain.model.entity.Cmr;
import tms.domain.model.entity.Ruta;
import tms.domain.model.enums.StatusRuta;
import tms.infrastructure.repository.CmrRepository;
import tms.infrastructure.repository.RutaRepository;

/** Serviciu REST de tip resursă: cursele (agregat cu foaia de parcurs, costul și alocările) și CMR-urile lor. */
@RestController
@RequestMapping("/api/rute")
public class RutaResource {

    @Autowired
    private RutaRepository rute;
    @Autowired
    private CmrRepository cmr;

    @GetMapping
    public List<Ruta> toate(@RequestParam(required = false) StatusRuta status) {
        return status == null ? rute.findAll() : rute.findByStatus(status);
    }

    @GetMapping("/{id}")
    public Ruta dupaId(@PathVariable Long id) {
        return rute.findById(id).orElseThrow(() -> new ResursaNegasitaException("Cursa", id));
    }

    @GetMapping("/{id}/cmr")
    public List<Cmr> cmrDeLaCursa(@PathVariable Long id) { return cmr.findByRutaId(id); }
}
