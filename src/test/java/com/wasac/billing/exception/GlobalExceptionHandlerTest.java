package com.wasac.billing.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.wasac.billing.dto.common.ErrorResponse;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void malformedJsonType_returnsHelpfulFieldError() {
        InvalidFormatException cause = InvalidFormatException.from(
                null, "Cannot deserialize value", "WTR-002", Long.class);
        cause.prependPath(new DummyPayload(null, null), "meterId");
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("Invalid JSON", cause, null);

        ResponseEntity<ErrorResponse> response = handler.handleMalformedJson(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).contains("invalid types");
        assertThat(response.getBody().fieldErrors()).containsEntry("meterId", "Invalid value type. Expected Long.");
    }

    @Test
    void malformedJsonSyntax_returnsGenericHelpfulMessage() {
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("Unexpected token", null);

        ResponseEntity<ErrorResponse> response = handler.handleMalformedJson(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).contains("Request body is invalid");
        assertThat(response.getBody().fieldErrors()).isNull();
    }

    private record DummyPayload(Long meterId, LocalDate readingDate) {}
}
