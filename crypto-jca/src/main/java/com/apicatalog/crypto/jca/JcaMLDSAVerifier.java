package com.apicatalog.crypto.jca;

import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;

/**
 * A verifier implementation for the ML-DSA algorithm using the Java
 * Cryptography Architecture (JCA).
 */
public final class JcaMLDSAVerifier {

    private static final String ALGORITHM = "ML-DSA-44";

    private static final JcaMLDSAVerifier INSTANCE = new JcaMLDSAVerifier();

    private JcaMLDSAVerifier() {
        // protected, reserved
    }

    /**
     * Retrieves the singleton instance of the ML-DSA-44 verifier.
     *
     * @return the ML-DSA-44 verifier instance
     */
    public static JcaMLDSAVerifier get44Instance() {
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

            var publicKey = toPublicKey(keyFactory, rawPublicKey);

            var verifier = Signature.getInstance(ALGORITHM);
            verifier.initVerify(publicKey);
            verifier.update(data);

            return verifier.verify(signature);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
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

    public static PublicKey toPublicKey(byte[] rawPublicKey) throws InvalidKeyException {
        try {
            return toPublicKey(KeyFactory.getInstance(ALGORITHM), rawPublicKey);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Converts a raw ML-DSA public key into a JCA PublicKey instance.
     *
     * @param keyFactory   the KeyFactory to generate the public key
     * @param rawPublicKey the raw byte array of the public key
     * @return the generated PublicKey instance
     * @throws InvalidKeyException if the provided raw key is invalid or unsupported
     */
    public static PublicKey toPublicKey(KeyFactory keyFactory, byte[] rawPublicKey) throws InvalidKeyException {
        byte[] x509Header;

        switch (rawPublicKey.length) {
        case 1312: // ML-DSA-44
            x509Header = new byte[] {
                    (byte) 0x30, (byte) 0x82, (byte) 0x05, (byte) 0x32,
                    (byte) 0x30, (byte) 0x0B, (byte) 0x06, (byte) 0x09,
                    (byte) 0x60, (byte) 0x86, (byte) 0x48, (byte) 0x01,
                    (byte) 0x65, (byte) 0x03, (byte) 0x04, (byte) 0x03, (byte) 0x11,
                    (byte) 0x03, (byte) 0x82, (byte) 0x05, (byte) 0x21, (byte) 0x00
            };
            break;
        case 1952: // ML-DSA-65
            x509Header = new byte[] {
                    (byte) 0x30, (byte) 0x82, (byte) 0x07, (byte) 0xB2,
                    (byte) 0x30, (byte) 0x0B, (byte) 0x06, (byte) 0x09,
                    (byte) 0x60, (byte) 0x86, (byte) 0x48, (byte) 0x01,
                    (byte) 0x65, (byte) 0x03, (byte) 0x04, (byte) 0x03, (byte) 0x12,
                    (byte) 0x03, (byte) 0x82, (byte) 0x07, (byte) 0xA1, (byte) 0x00
            };
            break;
        case 2592: // ML-DSA-87
            x509Header = new byte[] {
                    (byte) 0x30, (byte) 0x82, (byte) 0x0A, (byte) 0x32,
                    (byte) 0x30, (byte) 0x0B, (byte) 0x06, (byte) 0x09,
                    (byte) 0x60, (byte) 0x86, (byte) 0x48, (byte) 0x01,
                    (byte) 0x65, (byte) 0x03, (byte) 0x04, (byte) 0x03, (byte) 0x13,
                    (byte) 0x03, (byte) 0x82, (byte) 0x0A, (byte) 0x21, (byte) 0x00
            };
            break;
        default:
            throw new IllegalArgumentException("Unsupported raw ML-DSA public key length: " + rawPublicKey.length);
        }

        byte[] x509EncodedKey = new byte[x509Header.length + rawPublicKey.length];
        System.arraycopy(x509Header, 0, x509EncodedKey, 0, x509Header.length);
        System.arraycopy(rawPublicKey, 0, x509EncodedKey, x509Header.length, rawPublicKey.length);

        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(x509EncodedKey);

        try {
            return keyFactory.generatePublic(keySpec);
        } catch (InvalidKeySpecException e) {
            throw new InvalidKeyException(e);
        }
    }
}
