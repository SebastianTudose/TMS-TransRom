package tms.api.rpc;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tms.api.ActorResolver;
import tms.appservices.raportare.RaportareService;
import tms.domain.model.entity.Ruta;
import tms.domain.model.vo.IntervalTimp;
import tms.services.calcul.CentralizatorConsum;

/** REST-RPC: consultări (UC-10, UC-16). */
@RestController
@RequestMapping("/api/rapoarte")
public class RaportareRpc {

    @Autowired
    private RaportareService raportare;
    @Autowired
    private ActorResolver actori;

    /** Cursele șoferului autentificat (UC-10). */
    @GetMapping("/cursele-mele")
    public List<Ruta> curseleMele(@RequestHeader(ActorResolver.ANTET) String actor) {
        return raportare.curseleMele(actori.rezolva(actor));
    }

    /** Centralizator consum și costuri pe perioadă (ADMINISTRATOR, CONTABIL). */
    @GetMapping("/consum")
    public CentralizatorConsum consum(@RequestHeader(ActorResolver.ANTET) String actor,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inceput,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime sfarsit) {
        return raportare.centralizatorConsum(actori.rezolva(actor), new IntervalTimp(inceput, sfarsit));
    }
}
