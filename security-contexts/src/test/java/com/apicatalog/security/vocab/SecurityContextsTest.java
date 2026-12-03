package com.apicatalog.security.vocab;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.time.Duration;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SecurityContextsTest {

    static final HttpClient CLIENT = HttpClient.newBuilder().followRedirects(Redirect.ALWAYS).build();
    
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

    @ParameterizedTest
    @MethodSource("uris")
    void testIsUpToDate(String uri) throws IOException {
        assertTrue(SecurityContexts.context(uri).isUpToDate(CLIENT, Duration.ofSeconds(30)));
    }

    static Stream<String> uris() {
        return SecurityContexts.uris().stream();
    }
}
