package tms.api.dto;

import tms.domain.model.vo.IntervalTimp;
import tms.domain.model.vo.Locatie;

/** Date de intrare pentru planificarea unei curse (UC-03). */
public record RutaRequest(Long camionId, Long soferId, Locatie locatiePlecare, Locatie locatieDestinatie,
                          IntervalTimp intervalPlanificat) { }
