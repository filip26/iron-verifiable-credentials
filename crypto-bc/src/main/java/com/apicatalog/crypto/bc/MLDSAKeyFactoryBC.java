package com.apicatalog.crypto.bc;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;

import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.bouncycastle.crypto.params.MLDSAParameters;
import org.bouncycastle.crypto.params.MLDSAPublicKeyParameters;
import org.bouncycastle.pqc.crypto.util.PublicKeyFactory;
import org.bouncycastle.pqc.crypto.util.SubjectPublicKeyInfoFactory;

/**
 * A verifier for ML-DSA (Module-Lattice-Based Digital Signature Algorithm)
 * signatures utilizing the BouncyCastle provider.
 */
public final class MLDSAKeyFactoryBC {


    public static MLDSAPublicKeyParameters toPublicKeyParams(byte[] publicKey) {
        return new MLDSAPublicKeyParameters(MLDSAParameters.ml_dsa_44, publicKey);
    }

    public static MLDSAPublicKeyParameters toPublicKeyParams(PublicKey publicKey) throws InvalidKeyException {
        try {
            return (MLDSAPublicKeyParameters) PublicKeyFactory.createKey(publicKey.getEncoded());
        } catch (IOException | ClassCastException e) {
            throw new InvalidKeyException("Unsupported or invalid public key", e);
        }
    }

    private static PublicKey toPublicKey(byte[] publicKey) throws InvalidKeySpecException {
        try {
            var params = toPublicKeyParams(publicKey);
            SubjectPublicKeyInfo spki = SubjectPublicKeyInfoFactory.createSubjectPublicKeyInfo(params);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(spki.getEncoded());
            KeyFactory keyFactory = KeyFactory.getInstance("ML-DSA-44", "BC");
            return keyFactory.generatePublic(keySpec);
        } catch (IOException e) {
            throw new InvalidKeySpecException("Failed to encode ML-DSA-44 public key", e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        } catch (NoSuchProviderException e) {
            throw new IllegalStateException(e);
        }
    }
}