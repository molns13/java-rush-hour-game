// jelzi a hibás lépést stb.
package hu.nye.progtech.rushhour.exception;

public class InvalidMoveException extends GameException {
    public InvalidMoveException(String message) {
        super(message);
    }
}
