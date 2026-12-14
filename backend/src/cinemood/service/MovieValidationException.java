package cinemood.service;

public class MovieValidationException extends IllegalArgumentException {
    public MovieValidationException(String message) { super(message); }
}
