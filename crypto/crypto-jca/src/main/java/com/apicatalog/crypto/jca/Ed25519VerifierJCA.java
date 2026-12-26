package com.apicatalog.crypto.jca;

import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;

/**
 * A verifier implementation for Ed25519 signatures using the Java Cryptography
 * Architecture (JCA).
 */
public final class Ed25519VerifierJCA {

    private static final String ALGORITHM = "Ed25519";

    private static final Ed25519VerifierJCA INSTANCE = new Ed25519VerifierJCA();

    private Ed25519VerifierJCA() {
        // protected, reserved
    }

    /**
     * Retrieves the singleton instance of the Ed25519 verifier.
     *
     * @return the Ed25519 verifier instance
     */
    public static Ed25519VerifierJCA getInstance() {
        return INSTANCE;
    }

    /**
     * Verifies an Ed25519 signature for the given data using the provided raw
     * public key.
     *
     * @param rawPublicKey the raw byte array of the public key
     * @param data         the original data that was signed
     * @param signature    the signature to verify
     * @return true if the signature is valid, false otherwise
     * @throws InvalidKeyException if the provided key is invalid
     * @throws SignatureException  if an error occurs during signature verification
     */
    public boolean verify(byte[] rawPublicKey, byte[] data, byte[] signature)
            throws InvalidKeyException, SignatureException {

        try {
            var verifier = Signature.getInstance(ALGORITHM);
            verifier.initVerify(Ed25519KeyFactoryJCA.toPublicKey(KeyFactory.getInstance(ALGORITHM), rawPublicKey));
            verifier.update(data);

            return verifier.verify(signature);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        } catch (InvalidKeySpecException e) {
            throw new InvalidKeyException(e);
        }
    }

    /**
     * Verifies an Ed25519 signature for the given data using the provided public
     * key.
     *
     * @param publicKey the public key
     * @param data      the original data that was signed
     * @param signature the signature to verify
     * @return true if the signature is valid, false otherwise
     * @throws InvalidKeyException if the provided key is invalid
     * @throws SignatureException  if an error occurs during signature verification
     */
    public boolean verify(PublicKey publicKey, byte[] data, byte[] signature)
            throws InvalidKeyException, SignatureException {

        try {
            var verifier = Signature.getInstance(ALGORITHM);
            verifier.initVerify(publicKey);
            verifier.update(data);

            return verifier.verify(signature);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
