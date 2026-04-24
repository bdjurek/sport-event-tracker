package com.djaka.sporteventtracker.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RestApiErrorResponseTest {

    @Test
    void shouldReturnRestApiErrorResponse_WhenFromDomainExceptionIsCalled() {
        // given
        var errorCode = "test_error_code";
        var message = "Test error message";
        var domainException = new TestDomainException(errorCode, message);

        // when
        var response = RestApiErrorResponse.fromDomainException(domainException);

        // then
        assertThat(response)
            .isNotNull()
            .satisfies(res -> {
                assertThat(res.code()).isEqualTo(errorCode);
                assertThat(res.message()).isEqualTo(message);
            });
    }

    @Test
    void shouldReturnUnknownRestApiErrorResponse_WhenUnknownExceptionIsCalled() {
        // when
        var response = RestApiErrorResponse.unknownException();

        // then
        assertThat(response)
            .isNotNull()
            .satisfies(res -> {
                assertThat(res.code()).isEqualTo("unknown");
                assertThat(res.message()).isEqualTo("Internal server error has occurred.");
            });
    }

    private static class TestDomainException extends DomainException {
        protected TestDomainException(String errorCode, String message) {
            super(errorCode, message);
        }
    }
}
