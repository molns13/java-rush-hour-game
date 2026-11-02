//azt jelzi, hogy egy pályafájlt nem sikerült betölteni vagy értelmezni
package hu.nye.progtech.rushhour.exception;

public class LevelLoadException extends GameException {
    public LevelLoadException(String message) {
        super(message);
    }

    public LevelLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
