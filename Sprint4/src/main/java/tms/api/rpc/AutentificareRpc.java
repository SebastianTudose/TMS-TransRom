package tms.api.rpc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tms.api.dto.AutentificareRequest;
import tms.appservices.administrare.AutentificareService;
import tms.domain.model.entity.Utilizator;

/** REST-RPC: autentificarea (UC-01) expusă prin {@link AutentificareService}. */
@RestController
@RequestMapping("/api/autentificare")
public class AutentificareRpc {

    @Autowired
    private AutentificareService autentificare;

    @PostMapping
    public Utilizator autentifica(@RequestBody AutentificareRequest cerere) {
        return autentificare.autentifica(cerere.email(), cerere.hashParola());
    }
}
