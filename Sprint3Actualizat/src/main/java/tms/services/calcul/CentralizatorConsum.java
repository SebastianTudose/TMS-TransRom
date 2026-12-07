package tms.services.calcul;

import java.math.BigDecimal;
import java.util.List;
import tms.domain.model.enums.Moneda;

/** Vedere calculată „Centralizator consum și costuri auto" (RB-48). */
public record CentralizatorConsum(List<GrupCamion> grupuri, BigDecimal distantaTotala,
                                  BigDecimal costTotal, Moneda moneda) {
}
