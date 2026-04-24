package com.djaka.sporteventtracker.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DomainExceptionTest {

    @Test
    void shouldCorrectStoreErrorCodeAndMessage_WhenInitialized() {
        // given
        var errorCode = "test_error_code";
        var message = "Test error message";

        // when
        var domainException = new TestDomainException(errorCode, message);

        // then
        assertThat(domainException.getErrorCode()).isEqualTo(errorCode);
        assertThat(domainException.getMessage()).isEqualTo(message);
    }

    @Test
    void shouldExtendRuntimeException_WhenCreated() {
        // when
        var domainException = new TestDomainException("code", "message");

        // then
        assertThat(domainException).isInstanceOf(RuntimeException.class);
    }

    private static class TestDomainException extends DomainException {
        protected TestDomainException(String errorCode, String message) {
            super(errorCode, message);
        }
    }
}
