package com.apicatalog.security.vocab;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Provides static access to JSON-LD security contexts related to W3C Verifiable
 * Credentials (VCs).
 * <p>
 * This non-instantiable class maintains an immutable registry mapping context
 * URIs to local classpath resources and their corresponding integrity digests
 * for off-line context retrieval and validation.
 * <p>
 * All methods are thread-safe and stateless.
 * 
 * @see <a href="https://www.w3.org/TR/json-ld11/">JSON-LD 1.1</a>
 */
public final class SecurityContexts {

    /** W3C Verifiable Credentials Data Model v2 context URI. */
    public static final String VCDM_V2 = "https://www.w3.org/ns/credentials/v2";

    /** W3C Data Integrity v2 context URI. */
    public static final String VCDI_V2 = "https://w3id.org/security/data-integrity/v2";

    /** W3C DID Core v1 context URI. */
    public static final String DID_V1 = "https://www.w3.org/ns/did/v1";

    /** W3C Content Integrity Data (CID) v1 context URI. */
    public static final String CID_V1 = "https://www.w3.org/ns/cid/v1";

    /** Ed25519 2020 cryptographic suite v1 context URI. */
    public static final String ED25519_2020_V1 = "https://w3id.org/security/suites/ed25519-2020/v1";

    /** Multikey v1 context URI. */
    public static final String MULTIKEY_V1 = "https://w3id.org/security/multikey/v1";

    /** JSON Web Key v1 context URI. */
    public static final String JWK_V1 = "https://w3id.org/security/jwk/v1";

    /** W3C Verifiable Credentials Data Model v1 context URI. */
    public static final String VCDM_V1 = "https://www.w3.org/2018/credentials/v1";

    /** W3C Data Integrity v1 context URI. */
    public static final String VCDI_V1 = "https://w3id.org/security/data-integrity/v1";

    /**
     * Identifies a JSON-LD context document.
     *
     * @see <a href="https://www.w3.org/TR/json-ld11/#iana-considerations">IANA
     *      Considerations</a>
     */
    public static final String PROFILE = "http://www.w3.org/ns/json-ld#context";

    /** Immutable index of registered context resources. */
    private static final Map<String, ContextResource> INDEX = Map.of(

            VCDM_V2, new ContextResource(
                    VCDM_V2,
                    "credentials-v2.json",
                    "SHA-256",
                    "59955ced6697d61e03f2b2556febe5308ab16842846f5b586d7f1f7adec92734"),

            VCDI_V2, new ContextResource(
                    VCDI_V2,
                    "vcdi-v2.json",
                    "SHA-256",
                    "67f21e6e33a6c14e5ccfd2fc7865f7474fb71a04af7e94136cb399dfac8ae8f4"),

            DID_V1, new ContextResource(
                    DID_V1,
                    "did-v1.json",
                    "SHA-256",
                    "4f3eae5568c9c5f036a082088f9e192019ee06faa78973c87ff91d5421b88dad"),

            ED25519_2020_V1, new ContextResource(
                    ED25519_2020_V1,
                    "ed25519-2020-v1.json",
                    "SHA-256",
                    "b9e1ab971fd8bf2c7553e0c4a9438e0b9450afde1ea1ca5b2492368b9f549588"),

            MULTIKEY_V1, new ContextResource(
                    MULTIKEY_V1,
                    "multikey-v1.json",
                    "SHA-256",
                    "ba2c182de2d92f7e47184bcca8fcf0beaee6d3986c527bf664c195bbc7c58597"),

            JWK_V1, new ContextResource(
                    JWK_V1,
                    "jwk-v1.json",
                    "SHA-256",
                    "0f14b62f6071aafe00df265770ea0c7508e118247d79b7d861a406d2aa00bece"),

            CID_V1, new ContextResource(
                    CID_V1,
                    "cid-v1.json",
                    "SHA-256",
                    "ea216ecc1cb02cd39b693dba2250141e270ba0bf95890be107dd9a9e8e43de85"),

            VCDM_V1, new ContextResource(
                    VCDM_V1,
                    "credentials-v1.json",
                    "SHA-256",
                    "ab4ddd9a531758807a79a5b450510d61ae8d147eab966cc9a200c07095b0cdcc"),

            VCDI_V1, new ContextResource(
                    VCDI_V1,
                    "vcdi-v1.json",
                    "SHA-256",
                    "b5d829bd09aa7c42abc6efa0c8ed7635313b5487f37ccfce3ecd149ca9418554"));

    /** Buffer size used when computing message digests. */
    private static final int DIGEST_BUFFER_SIZE = 32 * 1024;

    /** HTTP Accept header value for JSON-LD context documents. */
    private static final String ACCEPT_HEADER = "application/ld+json;profile=\"http://www.w3.org/ns/json-ld#context\",application/json;q=0.9,*/*;q=0.1";

    /** Base classpath directory for context resources in this package. */
    private static final String CLASSPATH_BASE = "/"
            + SecurityContexts.class.getPackageName().replace('.', '/')
            + "/";

    private SecurityContexts() {
        // non-instantiable, static instance
    }

    /**
     * Returns the URIs of all registered local security contexts.
     *
     * @return an immutable set containing the registered context URIs
     */
    public static Set<String> uris() {
        return INDEX.keySet();
    }

    /**
     * Returns all registered local security contexts.
     *
     * @return an immutable collection containing the registered contexts
     */
    public static Collection<ContextResource> contexts() {
        return INDEX.values();
    }

    /**
     * Returns a mapping from registered context URIs to their full classpath
     * resource paths.
     *
     * @return an immutable map of context URIs to classpath resource paths
     */
    public static Map<String, String> classpaths() {
        var classpaths = HashMap.<String, String>newHashMap(INDEX.size());
        INDEX.forEach((uri, context) -> classpaths.put(uri, context.classpath()));
        return Map.copyOf(classpaths);
    }

    /**
     * Retrieves the local context resource associated with the given URI.
     *
     * @param uri the context URI
     * @return the corresponding context resource, or {@code null} if not found
     */
    public static ContextResource context(String uri) {
        return INDEX.get(uri);
    }

    /**
     * Opens an input stream for the local context contents associated with the
     * given URI.
     *
     * <p>
     * The caller is responsible for closing the returned stream.
     *
     * @param uri the context URI
     * @return an {@link InputStream} for the local context contents, or
     *         {@code null} if not found
     */
    public static InputStream contextAsStream(String uri) {
        var resource = INDEX.get(uri);
        return resource != null ? resource.asStream() : null;
    }

    /**
     * Returns the local context contents as a byte array.
     *
     * @param uri the context URI
     * @return a byte array containing the local context contents, or {@code null}
     *         if not found
     * @throws UncheckedIOException if an I/O error occurs while reading the
     *                              resource
     */
    public static byte[] contextAsBytes(String uri) {
        var resource = INDEX.get(uri);
        return resource != null ? resource.asBytes() : null;
    }

    /**
     * Computes the message digest of the contents of an input stream.
     * <p>
     * The stream is consumed but not closed by this method.
     *
     * @param is        the input stream whose contents are to be digested; must not
     *                  be {@code null}
     * @param algorithm the algorithm used to compute the context digest; must not
     *                  be {@code null}
     * @return the computed digest
     * @throws IllegalStateException if the digest algorithm is unavailable
     * @throws IOException           if an I/O error occurs while reading the stream
     */
    public static byte[] computeDigest(InputStream is, String algorithm) throws IOException {

        Objects.requireNonNull(is);
        Objects.requireNonNull(algorithm);

        try {
            var digestor = MessageDigest.getInstance(algorithm);

            byte[] buffer = new byte[DIGEST_BUFFER_SIZE];

            int count;
            while ((count = is.read(buffer)) != -1) {
                if (count > 0) {
                    digestor.update(buffer, 0, count);
                }
            }

            return digestor.digest();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Validates the supplied resource contents against the context digest.
     *
     * @param content   the resource contents; must not be {@code null}
     * @param algorithm the algorithm used to compute the context digest; must not
     *                  be {@code null}
     * @param digest    the expected context digest; must not be {@code null}
     * @return {@code true} if the contents match the expected context digest;
     *         {@code false} otherwise
     * @throws IllegalStateException if the algorithm is unavailable
     */
    public static boolean isValid(byte[] content, String algorithm, byte[] digest) {
        try {
            return MessageDigest.isEqual(
                    Objects.requireNonNull(digest),
                    MessageDigest.getInstance(algorithm)
                            .digest(Objects.requireNonNull(content)));

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Validates the supplied resource stream against the digest.
     * <p>
     * The stream is consumed but not closed by this method.
     *
     * @param is        the resource input stream; must not be {@code null}
     * @param algorithm the algorithm used to compute the context digest; must not
     *                  be {@code null}
     * @param digest    the expected context digest; must not be {@code null}
     * @return {@code true} if the contents match the expected digest; {@code false}
     *         otherwise
     * @throws IllegalStateException if the algorithm is unavailable
     * @throws IOException           if an I/O error occurs while reading the stream
     */
    public static boolean isValid(InputStream is, String algorithm, byte[] digest) throws IOException {
        return MessageDigest.isEqual(
                Objects.requireNonNull(digest),
                computeDigest(
                        Objects.requireNonNull(is),
                        Objects.requireNonNull(algorithm)));
    }

    /**
     * Fetches the origin context by resolving the context URI.
     * <p>
     * The request advertises support for JSON-LD context documents and JSON
     * responses. Only HTTP 200 responses are accepted.
     * <p>
     * The caller is responsible for closing the returned input stream.
     *
     * @param uri     the context URI; must not be {@code null}
     * @param client  the HTTP client to use; must not be {@code null}
     * @param timeout the request timeout; must not be {@code null}
     * @return the origin context contents as an input stream, or {@code null} if
     *         the response status is other than 200 or the request is interrupted
     * @throws IllegalArgumentException if the URI is invalid
     * @throws IOException              if an I/O error occurs while reading the
     *                                  origin context
     */
    public static InputStream fetch(String uri, HttpClient client, Duration timeout) throws IOException {

        Objects.requireNonNull(uri, "uri");
        Objects.requireNonNull(client, "client");
        Objects.requireNonNull(timeout, "timeout");

        var request = HttpRequest.newBuilder(URI.create(uri))
                .GET()
                .header("Accept", ACCEPT_HEADER)
                .timeout(timeout)
                .build();

        try {
            var response = client.send(request, BodyHandlers.ofInputStream());

            if (response.statusCode() == 200) {
                return response.body();

            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return null;
    }

    /**
     * Represents a local context together with its digest.
     * <p>
     * The digest can be obtained, for example, with:
     *
     * <pre>{@code
     * curl -sL -H "Accept: application/ld+json" CONTEXT | openssl dgst -sha256
     * }</pre>
     *
     * @param uri       the context identifier; must not be {@code null}
     * @param name      the relative classpath resource name; must not be
     *                  {@code null} or blank
     * @param algorithm the algorithm used to compute the context digest; must not
     *                  be {@code null}
     * @param digest    the context digest; must not be {@code null}
     */
    public static record ContextResource(
            String uri,
            String name,
            String algorithm,
            byte[] digest) {

        public ContextResource {
            Objects.requireNonNull(uri, "uri must not be null");
            Objects.requireNonNull(name, "classpath resource name must not be null");
            Objects.requireNonNull(algorithm, "digest algorithm must not be null");
            Objects.requireNonNull(digest, "digest value must not be null");
        }

        /**
         * Constructs a local context using a hexadecimal string representation of the
         * digest.
         *
         * @param uri       the context identifier; must not be {@code null}
         * @param name      the relative classpath resource name; must not be
         *                  {@code null} or blank
         * @param algorithm the algorithm used to compute the context digest; must not
         *                  be {@code null}
         * @param digest    the context digest as a hex string; must not be {@code null}
         */
        public ContextResource(String uri, String name, String algorithm, String digest) {
            this(uri, name, algorithm, HexFormat.of().parseHex(digest));
        }

        /**
         * Validates the local context.
         *
         * @return {@code true} if the local context contents match the expected digest;
         *         {@code false} otherwise
         * @throws UncheckedIOException  if an I/O error occurs while reading the local
         *                               context
         * @throws IllegalStateException if the algorithm is unavailable
         */
        public boolean isValid() {
            try (var is = asStream()) {
                return is != null && SecurityContexts.isValid(is, algorithm, digest);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /**
         * Returns the local context contents as a byte array.
         *
         * @return a byte array containing the local context contents, or {@code null}
         *         if the context is not found
         * @throws UncheckedIOException if an I/O error occurs while reading the local
         *                              context
         */
        public byte[] asBytes() {
            try {
                try (var is = asStream()) {
                    if (is != null) {
                        return is.readAllBytes();
                    }
                    return null;
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /**
         * Opens an {@link InputStream} to read the local context contents.
         * <p>
         * The caller is responsible for closing the returned stream.
         *
         * @return the resource input stream, or {@code null} if the resource cannot be
         *         found
         */
        public InputStream asStream() {
            return SecurityContexts.class.getResourceAsStream(name);
        }

        /**
         * Checks whether the origin context digest matches the registered digest.
         * <p>
         * The origin context is fetched and its digest is compared with the expected
         * digest registered. The local context is not read by this method.
         *
         * @param client  the HTTP client to use; must not be {@code null}
         * @param timeout the request timeout; must not be {@code null}
         * @return {@code true} if the origin context matches the registered digest;
         *         {@code false} otherwise
         * @throws IllegalArgumentException if the URI is invalid
         * @throws IOException              if reading the origin context fails
         * @throws IllegalStateException    if the algorithm is unavailable
         */
        public boolean isValid(HttpClient client, Duration timeout) throws IOException {
            try (var is = fetch(uri, client, timeout)) {
                return is != null && SecurityContexts.isValid(is, algorithm, digest);
            }
        }

        /**
         * Returns the full classpath path to the context resource.
         *
         * @return the classpath resource path
         */
        public String classpath() {
            return CLASSPATH_BASE + name;
        }

        /**
         * Opens an input stream to read the local context.
         *
         * @return the local context content input stream, or {@code null} if the local
         *         context cannot be found
         * 
         * @deprecated Use {@link #asStream()} instead.
         */
        @Deprecated(since = "2.0", forRemoval = true)
        public InputStream asInputStream() {
            return asStream();
        }
    }
}
