package tms.api.exception;

/** Resursa cerută prin URL nu există (HTTP 404). */
public class ResursaNegasitaException extends RuntimeException {
    public ResursaNegasitaException(String tip, Object id) { super(tip + " cu identificatorul " + id + " nu există"); }
}
