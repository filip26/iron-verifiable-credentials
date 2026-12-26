package com.apicatalog.crypto.jca;

import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;

/**
 * A verifier implementation for the ML-DSA algorithm using the Java
 * Cryptography Architecture (JCA).
 */
public final class MLDSAVerifierJCA {

    private static final String ALGORITHM = "ML-DSA-44";

    private static final MLDSAVerifierJCA INSTANCE = new MLDSAVerifierJCA();

    private MLDSAVerifierJCA() {
        // protected, reserved
    }

    /**
     * Retrieves the singleton instance of the ML-DSA-44 verifier.
     *
     * @return the ML-DSA-44 verifier instance
     */
    public static MLDSAVerifierJCA get44Instance() {
        return INSTANCE;
    }

    /**
     * Verifies a signature for the given data using the provided raw public key.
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
            var keyFactory = KeyFactory.getInstance(ALGORITHM);

            var publicKey = MLDSAKeyFactoryJCA.to44PublicKey(keyFactory, rawPublicKey);

            var verifier = Signature.getInstance(ALGORITHM);
            verifier.initVerify(publicKey);
            verifier.update(data);

            return verifier.verify(signature);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        } catch (InvalidKeySpecException e) {
            throw new InvalidKeyException(e);
        }
    }

    /**
     * Verifies a signature for the given data using the provided public key.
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
