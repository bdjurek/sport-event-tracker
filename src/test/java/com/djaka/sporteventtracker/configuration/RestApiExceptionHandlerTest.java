package com.djaka.sporteventtracker.configuration;

import com.djaka.sporteventtracker.common.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class RestApiExceptionHandlerTest {

    private RestApiExceptionHandler restApiExceptionHandler;

    @BeforeEach
    void setUp() {
        restApiExceptionHandler = new RestApiExceptionHandler();
    }

    @Test
    void shouldReturnResponseEntityWithBadRequestAndErrorResponse_WhenDomainExceptionIsHandled() {
        // given
        var errorCode = "test_error_code";
        var message = "Test domain message";
        var domainException = new TestDomainException(errorCode, message);

        // when
        var response = restApiExceptionHandler.handleException(domainException);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody())
            .isNotNull()
            .satisfies(errorResponse -> {
                assertThat(errorResponse.code()).isEqualTo(errorCode);
                assertThat(errorResponse.message()).isEqualTo(message);
            });
    }

    @Test
    void shouldReturnResponseEntityWithInternalServerErrorAndUnknownErrorResponse_WhenGenericExceptionIsHandled() {
        // given
        var exception = new RuntimeException("Generic error message");

        // when
        var response = restApiExceptionHandler.handleException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody())
            .isNotNull()
            .satisfies(errorResponse -> {
                assertThat(errorResponse.code()).isEqualTo("unknown");
                assertThat(errorResponse.message()).isEqualTo("Internal server error has occurred.");
            });
    }

    private static class TestDomainException extends DomainException {
        protected TestDomainException(String errorCode, String message) {
            super(errorCode, message);
        }
    }
}
