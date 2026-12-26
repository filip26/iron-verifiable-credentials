package com.apicatalog.crypto.jca;

import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;

/**
 * A signer implementation for the ML-DSA algorithm using the Java Cryptography
 * Architecture (JCA).
 */
public final class MLDSASignerJCA {

    private static final String ALGORITHM = "ML-DSA-44";

    private final PrivateKey privateKey;
    private SecureRandom random;

    /**
     * Constructs a new JcaMLDSASigner with the provided private key and secure
     * random instance.
     *
     * @param privateKey the private key used for signing
     * @param random     the secure random number generator, may be null
     */
    public MLDSASignerJCA(
            final PrivateKey privateKey,
            final SecureRandom random) {
        this.privateKey = privateKey;
        this.random = random;
    }

    /**
     * Creates a new ML-DSA-44 signer instance from a raw private key.
     *
     * @param privateKey the raw byte array of the private key
     * @return a new instance of JcaMLDSASigner
     * @throws InvalidKeySpecException if the provided key specification is invalid
     */
    public static MLDSASignerJCA new44Instance(final byte[] privateKey)
            throws InvalidKeySpecException {
        return new44Instance(privateKey, null);
    }

    /**
     * Creates a new ML-DSA-44 signer instance from a raw private key and a secure
     * random instance.
     *
     * @param privateKey the raw byte array of the private key
     * @param random     the secure random number generator
     * @return a new instance of JcaMLDSASigner
     * @throws InvalidKeySpecException if the provided key specification is invalid
     */
    public static MLDSASignerJCA new44Instance(
            final byte[] privateKey,
            final SecureRandom random) throws InvalidKeySpecException {

        try {
            return new MLDSASignerJCA(
                    MLDSAKeyFactoryJCA.to44PrivateKey(KeyFactory.getInstance(ALGORITHM), privateKey),
                    random);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Signs the given data using the ML-DSA algorithm.
     *
     * @param data the data to be signed
     * @return the generated signature
     * @throws SignatureException if an error occurs during the signing process
     */
    public byte[] sign(final byte[] data)
            throws SignatureException {

        try {
            var signature = Signature.getInstance(ALGORITHM);

            if (random != null) {
                signature.initSign(privateKey, random);
            } else {
                signature.initSign(privateKey);
            }

            signature.update(data);

            return signature.sign();

        } catch (InvalidKeyException e) {
            throw new IllegalStateException(
                    "Failed to initialize ML-DSA signer",
                    e);
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Failed to generate ML-DSA-44 signature",
                    e);
        }
    }

    /**
     * Sets the secure random instance for this signer.
     *
     * @param random the secure random number generator
     * @return this signer instance for method chaining
     */
    public MLDSASignerJCA random(final SecureRandom random) {
        this.random = random;
        return this;
    }
}