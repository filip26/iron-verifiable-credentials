package com.apicatalog.crypto.bc;

import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

/**
 * A signer for Ed25519 signatures utilizing the BouncyCastle provider.
 */
public final class Ed25519SignerBC {

    private static final String ALGORITHM = "Ed25519";
    
    private final BouncyCastleProvider provider;
    private final PrivateKey privateKey;

    /**
     * Constructs a new BCEd25519Signer instance.
     *
     * @param provider
     * @param privateKey the Ed25519 private key
     */
    public Ed25519SignerBC(BouncyCastleProvider provider, PrivateKey privateKey) {
        this.provider = provider;
        this.privateKey = privateKey;
    }

    /**
     * Creates a new Ed25519 signer instance using the given private key bytes.
     * 
     * @param provider
     * @param privateKey the raw bytes of the private key
     * @return a BCEd25519Signer instance
     * @throws NoSuchAlgorithmException if the Ed25519 algorithm is not available
     * @throws InvalidKeySpecException  if the private key specification is invalid
     */
    public static Ed25519SignerBC newInstance(BouncyCastleProvider provider, byte[] privateKey)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        return new Ed25519SignerBC(
                provider,
                Ed25519KeyFactoryBC.toPrivateKey(
                        KeyFactory.getInstance(ALGORITHM, provider),
                        privateKey));
    }

    /**
     * Generates an Ed25519 signature for the provided data.
     *
     * @param data the data to be signed
     * @return the raw bytes of the generated signature
     * @throws SignatureException if a signing error occurs
     */
    public byte[] sign(byte[] data) throws SignatureException {
        try {
            var signer = Signature.getInstance(ALGORITHM, provider);
            signer.initSign(privateKey);
            signer.update(data);
            return signer.sign();

        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException(e);
        }
    }
}