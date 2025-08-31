package org.ps.NewsSearch.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PageOutOfBoundException.class)
    public ResponseEntity<ErrorResponse> handlePageOutOfBoundException(PageOutOfBoundException exception) {
        return new ResponseEntity<>(new ErrorResponse(exception.getMessage(), HttpStatus.BAD_REQUEST.toString()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception exception) {
        return new ResponseEntity<>(new ErrorResponse("Something went wrong: " + exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.toString()), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> rateLimitException(Exception exception) {
        return new ResponseEntity<>(new ErrorResponse("Too may requests: " + exception.getMessage(), HttpStatus.TOO_MANY_REQUESTS.toString()), HttpStatus.TOO_MANY_REQUESTS);
    }
}
