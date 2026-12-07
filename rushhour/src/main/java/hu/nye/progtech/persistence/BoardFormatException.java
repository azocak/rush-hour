package hu.nye.progtech.persistence;

public class BoardFormatException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BoardFormatException(String message) {
        super(message);
    }

    public BoardFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
