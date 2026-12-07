package tms.appservices.workflow;

import tms.domain.model.entity.ComandaTransport;
import tms.domain.model.entity.Utilizator;

/** Servicii de workflow pentru comenzi (UC-02). Toate cer rolul DISPECER; rezultatul este persistat. */
public interface ComandaWorkflowService {
    ComandaTransport creeazaComanda(Utilizator u, ComandaTransport comanda);
    ComandaTransport modificaComanda(Utilizator u, ComandaTransport comanda);
    ComandaTransport anuleazaComanda(Utilizator u, ComandaTransport comanda);
}
