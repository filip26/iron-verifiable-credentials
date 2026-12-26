package com.apicatalog.crypto.bc;

import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

/**
 * A verifier for Ed25519 signatures utilizing the BouncyCastle provider.
 */
public final class Ed25519VerifierBC {

    private static final String ALGORITHM = "Ed25519";
    
    private final BouncyCastleProvider provider;

    public Ed25519VerifierBC(BouncyCastleProvider provider) {
        this.provider = provider;
    }

    /**
     * Creates a new verifier for Ed25519 signatures utilizing the BouncyCastle
     * provider.
     */
    public static Ed25519VerifierBC newInstance(BouncyCastleProvider provider) {
        return new Ed25519VerifierBC(provider);
    }

    /**
     * Verifies an Ed25519 signature against the given data and public key.
     *
     * @param publicKey the raw bytes of the public key
     * @param data      the data that was signed
     * @param signature the raw signature bytes to verify
     * @return true if the signature is valid, false otherwise
     * @throws SignatureException  if a signature parsing or verification error
     *                             occurs
     * @throws InvalidKeyException if the provided public key is invalid
     */
    public boolean verify(byte[] publicKey, byte[] data, byte[] signature)
            throws SignatureException, InvalidKeyException {

        try {
            var verifier = Signature.getInstance(ALGORITHM, provider);

            verifier.initVerify(Ed25519KeyFactoryBC.toPublicKey(
                    KeyFactory.getInstance(ALGORITHM, provider),
                    publicKey));
            verifier.update(data);

            return verifier.verify(signature);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);

        } catch (InvalidKeySpecException e) {
            throw new InvalidKeyException(e);

        }
    }

    /**
     * Verifies an Ed25519 signature against the given data and public key.
     *
     * @param publicKey the public key
     * @param data      the data that was signed
     * @param signature the raw signature bytes to verify
     * @return true if the signature is valid, false otherwise
     * @throws SignatureException  if a signature parsing or verification error
     *                             occurs
     * @throws InvalidKeyException if the provided public key is invalid
     */
    public boolean verify(PublicKey publicKey, byte[] data, byte[] signature)
            throws SignatureException, InvalidKeyException {
        try {
            var verifier = Signature.getInstance(ALGORITHM, provider);
            verifier.initVerify(publicKey);
            verifier.update(data);
            return verifier.verify(signature);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}