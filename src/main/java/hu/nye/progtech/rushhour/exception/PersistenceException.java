//Ez jelzi majd az adatbázis-műveletek hibáit, például ha nem sikerül elmenteni egy győzelmet.
package hu.nye.progtech.rushhour.exception;

public class PersistenceException extends GameException {
    public PersistenceException(String message) {
        super(message);
    }

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
