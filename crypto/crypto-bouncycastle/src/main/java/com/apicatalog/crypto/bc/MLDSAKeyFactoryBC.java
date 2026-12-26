package com.apicatalog.crypto.bc;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.function.Function;

import org.bouncycastle.asn1.nist.NISTObjectIdentifiers;
import org.bouncycastle.asn1.x509.AlgorithmIdentifier;
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.bouncycastle.crypto.params.MLDSAParameters;
import org.bouncycastle.crypto.params.MLDSAPrivateKeyParameters;
import org.bouncycastle.crypto.params.MLDSAPublicKeyParameters;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.pqc.crypto.util.PublicKeyFactory;

/**
 * A verifier for ML-DSA (Module-Lattice-Based Digital Signature Algorithm)
 * signatures utilizing the BouncyCastle provider.
 */
public final class MLDSAKeyFactoryBC {

    private final KeyFactory keyFactory;
    private final Function<byte[], MLDSAPublicKeyParameters> publicKeyParamsFactory;

    private MLDSAKeyFactoryBC(KeyFactory keyFactory, Function<byte[], MLDSAPublicKeyParameters> publicKeyParamsFactory) {
        this.keyFactory = keyFactory;
        this.publicKeyParamsFactory = publicKeyParamsFactory;
    }

    public static MLDSAKeyFactoryBC new44Instance(BouncyCastleProvider provider) {
        try {
            return new MLDSAKeyFactoryBC(
                    KeyFactory.getInstance("ML-DSA-44", provider),
                    MLDSAKeyFactoryBC::to44PublicKeyParams);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public PublicKey toPublicKey(byte[] publicKey) throws InvalidKeySpecException {
        try {
            var params = to44PublicKeyParams(publicKey);
            AlgorithmIdentifier algId = new AlgorithmIdentifier(NISTObjectIdentifiers.id_ml_dsa_44);
            SubjectPublicKeyInfo spki = new SubjectPublicKeyInfo(algId, params.getEncoded());
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(spki.getEncoded());
            return keyFactory.generatePublic(keySpec);
        } catch (IOException e) {
            throw new InvalidKeySpecException("Failed to encode ML-DSA-44 public key", e);
        }
    }

    public static MLDSAPublicKeyParameters toPublicKeyParams(PublicKey publicKey) throws InvalidKeyException {
        try {
            return (MLDSAPublicKeyParameters) PublicKeyFactory.createKey(publicKey.getEncoded());
        } catch (IOException | ClassCastException e) {
            throw new InvalidKeyException("Unsupported or invalid public key", e);
        }
    }

    public static MLDSAPublicKeyParameters to44PublicKeyParams(byte[] publicKey) {
        return new MLDSAPublicKeyParameters(MLDSAParameters.ml_dsa_44, publicKey);
    }

    public static MLDSAPrivateKeyParameters to44PrivateKeyParams(byte[] privKey) {
        return new MLDSAPrivateKeyParameters(MLDSAParameters.ml_dsa_44, privKey);
    }
}