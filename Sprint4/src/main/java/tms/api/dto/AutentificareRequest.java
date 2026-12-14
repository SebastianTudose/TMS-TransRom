package tms.api.dto;

/** Corpul cererii de autentificare. */
public record AutentificareRequest(String email, String hashParola) { }
