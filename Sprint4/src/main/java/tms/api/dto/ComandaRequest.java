package tms.api.dto;

import java.time.LocalDate;
import java.util.List;
import tms.domain.model.vo.Locatie;
import tms.domain.model.vo.SumaMonetara;

/** Date de intrare pentru o comandă; numărul, data, starea și câmpurile calculate sunt stabilite de server. */
public record ComandaRequest(Long clientId, Locatie locatieIncarcare, Locatie locatieDescarcare,
                             SumaMonetara tarifAgreat, LocalDate dataLimitaLivrare, List<LinieRequest> linii) { }
