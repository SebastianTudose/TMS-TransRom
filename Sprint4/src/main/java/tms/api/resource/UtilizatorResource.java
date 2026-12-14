package tms.api.resource;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tms.api.exception.ResursaNegasitaException;
import tms.domain.model.entity.Utilizator;
import tms.infrastructure.repository.UtilizatorRepository;

/** Serviciu REST de tip resursă: conturile de utilizator (hash-ul parolei nu apare în JSON). */
@RestController
@RequestMapping("/api/utilizatori")
public class UtilizatorResource {

    @Autowired
    private UtilizatorRepository utilizatori;

    @GetMapping
    public List<Utilizator> toti(@RequestParam(defaultValue = "false") boolean doarActivi) {
        return doarActivi ? utilizatori.findByActivTrue() : utilizatori.findAll();
    }

    @GetMapping("/{id}")
    public Utilizator dupaId(@PathVariable Long id) {
        return utilizatori.findById(id).orElseThrow(() -> new ResursaNegasitaException("Utilizatorul", id));
    }
}
