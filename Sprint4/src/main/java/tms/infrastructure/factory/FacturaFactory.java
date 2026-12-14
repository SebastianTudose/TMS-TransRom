package tms.infrastructure.factory;

import java.time.LocalDate;
import java.util.List;
import tms.domain.model.entity.Client;
import tms.domain.model.entity.ComandaTransport;
import tms.domain.model.entity.Factura;

/** Fabrică pentru agregatul Factura: o linie pentru fiecare comandă, total calculat cu discountul clientului. */
public interface FacturaFactory {
    Factura creeaza(Client client, List<ComandaTransport> comenzi, LocalDate dataScadenta);
}
