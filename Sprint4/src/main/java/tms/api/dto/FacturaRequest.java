package tms.api.dto;

import java.time.LocalDate;
import java.util.List;

/** Emiterea unei facturi pentru comenzile livrate ale unui client. */
public record FacturaRequest(Long clientId, List<Long> comenziIds, LocalDate dataScadenta) { }
