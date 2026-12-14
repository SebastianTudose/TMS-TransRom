package tms.api.dto;

import java.math.BigDecimal;

/** O linie de marfă din cererea de creare/modificare a unei comenzi. */
public record LinieRequest(String descriereMarfa, int cantitate, BigDecimal greutateUnitaraKg, BigDecimal volumUnitarM3) { }
