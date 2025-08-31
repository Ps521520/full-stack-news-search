package org.ps.NewsSearch.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldReturnBadRequestResponse() {
        String message = "Page number out of bounds";
        PageOutOfBoundException exception = new PageOutOfBoundException(message);

        ResponseEntity<ErrorResponse> response = handler.handlePageOutOfBoundException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo(message);
    }

    @Test
    void shouldReturnInternalServerErrorResponse() {
        Exception exception = new Exception("Unexpected failure");

        ResponseEntity<ErrorResponse> response = handler.handleGeneralException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).contains("Something went wrong: Unexpected failure");
    }
}
