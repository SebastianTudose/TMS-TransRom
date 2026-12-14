package tms.appservices.raportare;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tms.domain.model.entity.Camion;
import tms.domain.model.entity.Ruta;
import tms.domain.model.entity.Utilizator;
import tms.domain.model.enums.Rol;
import tms.domain.model.enums.StatusRuta;
import tms.domain.model.vo.IntervalTimp;
import tms.infrastructure.repository.CamionRepository;
import tms.infrastructure.repository.RutaRepository;
import tms.services.calcul.CalculService;
import tms.services.calcul.CentralizatorConsum;
import tms.services.validation.ValidationService;

@Service
@Transactional(readOnly = true)
public class RaportareServiceImpl implements RaportareService {

    private final ValidationService validare;
    private final CalculService calcul;
    private final RutaRepository rute;
    private final CamionRepository camioane;

    public RaportareServiceImpl(ValidationService validare, CalculService calcul, RutaRepository rute, CamionRepository camioane) {
        this.validare = validare; this.calcul = calcul; this.rute = rute; this.camioane = camioane;
    }

    @Override
    public List<Ruta> curseleMele(Utilizator sofer) {
        validare.verificaAcces(sofer, Rol.SOFER);
        return rute.findBySoferIdOrderByIntervalPlanificatInceputAsc(sofer.getId());
    }

    @Override
    public CentralizatorConsum centralizatorConsum(Utilizator utilizator, IntervalTimp perioada) {
        validare.verificaAcces(utilizator, Rol.ADMINISTRATOR, Rol.CONTABIL);
        List<Ruta> finalizate = rute.findCuCostInPerioada(StatusRuta.FINALIZATA, perioada.inceput(), perioada.sfarsit());
        Set<Long> idCamioane = finalizate.stream().map(Ruta::getCamionId).collect(Collectors.toSet());
        Map<Long, Camion> pePId = new HashMap<>();
        camioane.findAllById(idCamioane).forEach(c -> pePId.put(c.getId(), c));
        return calcul.centralizatorConsum(finalizate, pePId, perioada);
    }
}
