package service;

/** Erreur métier dont le message peut être affiché à l'utilisateur. */
public class ServiceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }
}
