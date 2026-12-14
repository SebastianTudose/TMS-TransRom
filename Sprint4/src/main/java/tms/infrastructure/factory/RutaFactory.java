package tms.infrastructure.factory;

import tms.domain.model.entity.Ruta;
import tms.domain.model.vo.IntervalTimp;
import tms.domain.model.vo.Locatie;

/** Fabrică pentru agregatul Ruta: o cursă nouă este PLANIFICATA și primește cod unic. */
public interface RutaFactory {
    Ruta creeaza(Long camionId, Long soferId, Locatie plecare, Locatie destinatie, IntervalTimp intervalPlanificat);
}
