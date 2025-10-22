package Mohaymen.Messenger.Exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseException.class)
    public ResponseEntity<?> handle(ResponseException e){
        return ResponseEntity.status(e.getStatus()).body(e.getMessage());
    }
}
