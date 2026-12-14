package tms.infrastructure.factory;

import java.math.BigDecimal;
import tms.domain.model.entity.Cmr;
import tms.domain.model.entity.ComandaTransport;
import tms.domain.model.entity.Ruta;

/** Fabrică pentru agregatul Cmr (RB-26). */
public interface CmrFactory {
    Cmr emite(Ruta ruta, ComandaTransport comanda, BigDecimal greutateBruta);
}
