package tms.api.exception;

/** Cererea nu identifică un cont valid prin antetul {@code X-Utilizator} (HTTP 401). */
public class NeautentificatException extends RuntimeException {
    public NeautentificatException(String mesaj) { super(mesaj); }
}
