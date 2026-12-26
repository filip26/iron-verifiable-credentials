package com.apicatalog.crypto.bc;

import java.security.InvalidKeyException;
import java.security.PublicKey;
import java.security.SignatureException;

import org.bouncycastle.crypto.params.MLDSAPublicKeyParameters;
import org.bouncycastle.crypto.signers.MLDSASigner;
import org.bouncycastle.jcajce.interfaces.MLDSAPublicKey;

/**
 * A verifier for ML-DSA (Module-Lattice-Based Digital Signature Algorithm)
 * signatures utilizing the BouncyCastle provider.
 */
public final class MLDSAVerifierBC {

    private static final MLDSAVerifierBC INSTANCE = new MLDSAVerifierBC();

    private MLDSAVerifierBC() {
        // protected, reserved
    }

    /**
     * Retrieves the singleton verifier instance configured for ML-DSA-44.
     *
     * @return the BCMLDSAVerifier instance
     */
    public static MLDSAVerifierBC get44Instance() {
        return INSTANCE;
    }

    /**
     * Verifies the ML-DSA-44 signature against the given data and public key.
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
        return verify(MLDSAKeyFactoryBC.to44PublicKeyParams(publicKey), data, signature);
    }

    /**
     * Verifies the ML-DSA-44 signature against the given data and public key.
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

        if (publicKey instanceof MLDSAPublicKey bcPublicKey) {
            return verify(
                    MLDSAKeyFactoryBC.to44PublicKeyParams(bcPublicKey.getPublicData()),
                    data,
                    signature);

        }
        return verify(
                MLDSAKeyFactoryBC.toPublicKeyParams(publicKey),
                data,
                signature);
    }

    /**
     * Verifies the ML-DSA-44 signature against the given data and public key
     * parameters.
     *
     * @param publicKeyParams the public key parameters
     * @param data            the data that was signed
     * @param signature       the raw signature bytes to verify
     * @return true if the signature is valid, false otherwise
     * @throws SignatureException  if a signature parsing or verification error
     *                             occurs
     * @throws InvalidKeyException if the provided public key is invalid
     */
    public boolean verify(MLDSAPublicKeyParameters publicKeyParams, byte[] data, byte[] signature)
            throws SignatureException, InvalidKeyException {

        var verifier = new MLDSASigner();

        verifier.init(false, publicKeyParams);
        verifier.update(data, 0, data.length);

        return verifier.verifySignature(signature);
    }
}