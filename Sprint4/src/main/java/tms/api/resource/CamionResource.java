package tms.api.resource;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tms.api.exception.ResursaNegasitaException;
import tms.domain.model.entity.Camion;
import tms.domain.model.enums.StatusCamion;
import tms.infrastructure.repository.CamionRepository;

/** Serviciu REST de tip resursă: flota de camioane (citire prin repository). */
@RestController
@RequestMapping("/api/camioane")
public class CamionResource {

    @Autowired
    private CamionRepository camioane;

    @GetMapping
    public List<Camion> toate(@RequestParam(required = false) StatusCamion status) {
        return status == null ? camioane.findAll() : camioane.findByStatusTehnic(status);
    }

    @GetMapping("/{id}")
    public Camion dupaId(@PathVariable Long id) {
        return camioane.findById(id).orElseThrow(() -> new ResursaNegasitaException("Camionul", id));
    }
}
