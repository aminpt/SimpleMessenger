package Mohaymen.Messenger.Exception;

import org.springframework.http.HttpStatus;

public class ResponseException extends RuntimeException {
    private final HttpStatus status;

    public ResponseException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static ResponseException of(String message, HttpStatus status) {
        return new ResponseException(message, status);
    }
}
