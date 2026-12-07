package tms.infrastructure.factory;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import tms.domain.model.entity.ComandaTransport;
import tms.domain.model.entity.LinieComanda;
import tms.domain.model.enums.StatusComanda;
import tms.domain.model.exception.BusinessRuleException;
import tms.domain.model.vo.Locatie;
import tms.domain.model.vo.SumaMonetara;
import tms.infrastructure.repository.ClientRepository;
import tms.services.calcul.CalculService;
import tms.services.cod.SecventaCoduriService;

@Service
public class ComandaTransportFactoryImpl implements ComandaTransportFactory {

    private final SecventaCoduriService coduri;
    private final CalculService calcul;
    private final Clock clock;
    private final ClientRepository clienti;

    public ComandaTransportFactoryImpl(SecventaCoduriService coduri, CalculService calcul, Clock clock, ClientRepository clienti) {
        this.coduri = coduri; this.calcul = calcul; this.clock = clock; this.clienti = clienti;
    }

    @Override
    public ComandaTransport creeaza(Long clientId, Locatie incarcare, Locatie descarcare,
                                    SumaMonetara tarif, LocalDate dataLimitaLivrare, List<LinieComanda> linii) {
        if (clientId != null && !clienti.existsById(clientId))
            throw new BusinessRuleException("RB-16", "Clientul comenzii nu există");
        ComandaTransport c = new ComandaTransport();
        c.setNrComanda(coduri.urmatorulCod("CMD"));
        c.setClientId(clientId);
        c.setDataComanda(LocalDate.now(clock));
        c.setDataLimitaLivrare(dataLimitaLivrare);
        c.setLocatieIncarcare(incarcare);
        c.setLocatieDescarcare(descarcare);
        c.setTarifAgreat(tarif);
        c.setStatus(StatusComanda.NOUA);
        if (linii != null) linii.forEach(c::addLinie);
        c.getLinii().forEach(calcul::recalculeazaLinie);      // câmpuri calculate (RB-44)
        return c;
    }

    @Override
    public LinieComanda creeazaLinie(String descriereMarfa, int cantitate, BigDecimal greutateUnitaraKg, BigDecimal volumUnitarM3) {
        LinieComanda l = new LinieComanda();
        l.setDescriereMarfa(descriereMarfa);
        l.setCantitate(cantitate);
        l.setGreutateUnitaraKg(greutateUnitaraKg);
        l.setVolumUnitarM3(volumUnitarM3);
        calcul.recalculeazaLinie(l);
        return l;
    }
}
