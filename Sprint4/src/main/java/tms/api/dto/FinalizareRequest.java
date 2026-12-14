package tms.api.dto;

import java.math.BigDecimal;
import tms.domain.model.vo.SumaMonetara;

/** Finalizarea sau corectarea finalizării unei curse (UC-07, UC-08). */
public record FinalizareRequest(BigDecimal kmSosire, BigDecimal consumLitri, SumaMonetara pretPerLitru) { }
