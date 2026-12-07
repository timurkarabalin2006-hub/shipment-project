package kz.nku.shipment.repository;

/**
 * Storage-independent error. Hides SQLException / MongoException from the
 * service layer, so business logic never depends on a concrete database.
 */
public class RepositoryException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
