package com.apicatalog.security.vocab;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SecurityContextsTest {

    @ParameterizedTest
    @MethodSource("uris")
    void testIsValid(String uri) {
        assertTrue(SecurityContexts.context(uri).isValid());
    }

    @ParameterizedTest
    @MethodSource("uris")
    void testAsStream(String uri) throws IOException {
        try (var is = SecurityContexts.contextAsStream(uri)) {
            assertNotNull(is);
        }
    }

    @ParameterizedTest
    @MethodSource("uris")
    void testAsBytes(String uri) throws IOException {
        assertNotNull(SecurityContexts.contextAsBytes(uri));
    }

    static Stream<String> uris() {
        return SecurityContexts.uris().stream();
    }
}
