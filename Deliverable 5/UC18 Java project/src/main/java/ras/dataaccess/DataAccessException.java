package ras.dataaccess;

/** Raised when the database cannot be read or written, so that no SQL type leaves this layer. */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
