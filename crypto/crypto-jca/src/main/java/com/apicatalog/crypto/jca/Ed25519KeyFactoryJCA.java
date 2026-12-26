package com.apicatalog.crypto.jca;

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

public final class Ed25519KeyFactoryJCA {

    private static final String ALGORITHM = "Ed25519";

    private final KeyFactory keyFactory;

    public Ed25519KeyFactoryJCA(KeyFactory keyFactory) {
        this.keyFactory = keyFactory;
    }

    public static Ed25519KeyFactoryJCA newInstance() {
        try {
            return new Ed25519KeyFactoryJCA(KeyFactory.getInstance(ALGORITHM));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException();
        }
    }

    public PublicKey toPublicKey(byte[] compressed) throws InvalidKeySpecException {
        return toPublicKey(keyFactory, compressed);
    }

    public PrivateKey toPrivateKey(byte[] compressed) throws InvalidKeySpecException {
        return toPrivateKey(keyFactory, compressed);
    }

    /**
     * Loads Ed25519 from 32-byte raw format. Note: Ed25519 raw keys are
     * Little-Endian; Java's EdECPoint expects the standard RFC 8032 representation.
     */
    public static PublicKey toPublicKey(KeyFactory keyFactory, byte[] rawPublicKey) throws InvalidKeySpecException {
        // Ed25519 raw keys are essentially the Y-coordinate with a parity bit.
        // We must reverse the array because Java's BigInteger (used internally
        // by some providers) is Big-Endian, while Ed25519 is Little-Endian.
        byte[] reversed = reverse(rawPublicKey.clone());

        // The EdECPoint takes the BigInteger representation of the encoded point
        BigInteger y = new BigInteger(1, reversed);
        EdECPoint point = new EdECPoint(y.testBit(255), y);

        // Construct the spec for Ed25519
        NamedParameterSpec paramSpec = NamedParameterSpec.ED25519;
        EdECPublicKeySpec spec = new EdECPublicKeySpec(paramSpec, point);

        return keyFactory.generatePublic(spec);
    }

    /**
     * Loads Ed25519 from 32-byte raw format.
     * 
     * @throws InvalidKeySpecException
     */
    public static PrivateKey toPrivateKey(KeyFactory keyFactory, byte[] rawPrivateKey) throws InvalidKeySpecException {
        // Construct the spec for Ed25519 using the raw byte array directly
        NamedParameterSpec paramSpec = NamedParameterSpec.ED25519;
        var spec = new EdECPrivateKeySpec(paramSpec, rawPrivateKey);

        return keyFactory.generatePrivate(spec);
    }

    private static byte[] reverse(byte[] array) {
        for (int i = 0; i < array.length / 2; i++) {
            byte temp = array[i];
            array[i] = array[array.length - 1 - i];
            array[array.length - 1 - i] = temp;
        }
        return array;
    }
}
