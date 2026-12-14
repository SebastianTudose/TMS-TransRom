package tms.api.resource;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tms.api.exception.ResursaNegasitaException;
import tms.domain.model.entity.Client;
import tms.infrastructure.repository.ClientRepository;

/** Serviciu REST de tip resursă: clienții (citire prin repository). Modificările trec prin {@code AdministrareService}. */
@RestController
@RequestMapping("/api/clienti")
public class ClientResource {

    @Autowired
    private ClientRepository clienti;

    @GetMapping
    public List<Client> toti(@RequestParam(required = false) String denumire) {
        return denumire == null ? clienti.findAll() : clienti.findByDenumireContainingIgnoreCase(denumire);
    }

    @GetMapping("/{id}")
    public Client dupaId(@PathVariable Long id) {
        return clienti.findById(id).orElseThrow(() -> new ResursaNegasitaException("Clientul", id));
    }

    @GetMapping("/cu-sold-debitor")
    public List<Client> cuSoldDebitor() { return clienti.findCuSoldDebitor(); }
}
