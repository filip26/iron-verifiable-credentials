package com.apicatalog.crypto.jca;

import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;

/**
 * A signer implementation for Ed25519 signatures using the Java Cryptography
 * Architecture (JCA).
 */
public final class Ed25519SignerJCA {

    private final PrivateKey privateKey;

    /**
     * Constructs a new JcaEd25519Signer with the provided private key.
     *
     * @param privateKey the private key used for signing
     */
    public Ed25519SignerJCA(PrivateKey privateKey) {
        this.privateKey = privateKey;
    }

    /**
     * Creates a new Ed25519 signer instance from a raw private key.
     *
     * @param privateKey the raw byte array of the private key
     * @return a new instance of JcaEd25519Signer
     * @throws InvalidKeySpecException  if the provided key specification is invalid
     * @throws NoSuchAlgorithmException
     */
    public static Ed25519SignerJCA newInstance(byte[] privateKey)
            throws InvalidKeySpecException, NoSuchAlgorithmException {
        return new Ed25519SignerJCA(Ed25519KeyFactoryJCA.toPrivateKey(KeyFactory.getInstance("Ed25519"), privateKey));
    }

    /**
     * Signs the given data using the Ed25519 algorithm.
     *
     * @param data the data to be signed
     * @return the generated signature
     * @throws SignatureException if an error occurs during the signing process
     */
    public byte[] sign(byte[] data) throws SignatureException {

        try {
            var signer = Signature.getInstance("Ed25519");
            signer.initSign(privateKey);
            signer.update(data);

            return signer.sign();

        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException(e);
        }
    }
}
