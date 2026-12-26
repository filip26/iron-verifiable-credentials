package com.apicatalog.crypto.bc;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.EdECPoint;
import java.security.spec.EdECPrivateKeySpec;
import java.security.spec.EdECPublicKeySpec;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.NamedParameterSpec;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

public final class Ed25519KeyFactoryBC {

    private static final String ALGORITHM = "Ed25519";
    
    private final KeyFactory keyFactory;

    private Ed25519KeyFactoryBC(KeyFactory keyFactory) {
        this.keyFactory = keyFactory;
    }

    public static Ed25519KeyFactoryBC newInstance(BouncyCastleProvider provider) {
        try {
            return new Ed25519KeyFactoryBC(KeyFactory.getInstance(ALGORITHM, provider));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public PublicKey toPublicKey(byte[] compressed) throws InvalidKeySpecException {
        return toPublicKey(keyFactory, compressed);
    }

    public static PublicKey toPublicKey(KeyFactory keyFactory, byte[] publicKey)
            throws InvalidKeySpecException {

        // determine if x was odd.
        boolean xisodd = false;

        int lastbyteInt = publicKey[publicKey.length - 1];

        if ((lastbyteInt & 255) >> 7 == 1) {
            xisodd = true;
        }

        // make public key copy
        byte[] key = new byte[publicKey.length];
        System.arraycopy(publicKey, 0, key, 0, key.length);

        // make sure most significant bit will be 0 - after reversing.
        key[key.length - 1] &= 127;

        key = reverse(key);

        BigInteger y = new BigInteger(1, key);

        NamedParameterSpec paramSpec = new NamedParameterSpec(keyFactory.getAlgorithm());
        EdECPoint ep = new EdECPoint(xisodd, y);
        EdECPublicKeySpec pubSpec = new EdECPublicKeySpec(paramSpec, ep);
        return keyFactory.generatePublic(pubSpec);
    }

    public static PrivateKey toPrivateKey(KeyFactory keyFactory, byte[] privateKey) throws InvalidKeySpecException {
        NamedParameterSpec paramSpec = new NamedParameterSpec(keyFactory.getAlgorithm());
        EdECPrivateKeySpec spec = new EdECPrivateKeySpec(paramSpec, privateKey);
        return keyFactory.generatePrivate(spec);
    }

    private static byte[] reverse(byte[] data) {
        final byte[] reversed = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            reversed[data.length - i - 1] = data[i];
        }
        return reversed;
    }

}
