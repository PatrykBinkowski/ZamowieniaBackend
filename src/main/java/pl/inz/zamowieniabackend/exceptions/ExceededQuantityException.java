package pl.inz.zamowieniabackend.exceptions;

public class ExceededQuantityException extends Exception {
    public ExceededQuantityException(String message) {
        super(message);
    }
}
