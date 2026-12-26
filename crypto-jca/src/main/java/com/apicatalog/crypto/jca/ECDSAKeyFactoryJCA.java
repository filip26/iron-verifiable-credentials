package com.apicatalog.crypto.jca;

import java.math.BigInteger;
import java.security.AlgorithmParameters;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.ECPrivateKeySpec;
import java.security.spec.ECPublicKeySpec;
import java.security.spec.EllipticCurve;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.InvalidParameterSpecException;

public final class ECDSAKeyFactoryJCA {

    private static final String P256_CURVE_NAME = "secp256r1";
    private static final String P384_CURVE_NAME = "secp384r1";

    private final KeyFactory keyFactory;
    private final String curve;

    public ECDSAKeyFactoryJCA(String curve, KeyFactory keyFactory) {
        this.curve = curve;
        this.keyFactory = keyFactory;
    }

    public static ECDSAKeyFactoryJCA newP256Instance() {
        try {
            return new ECDSAKeyFactoryJCA(P256_CURVE_NAME, KeyFactory.getInstance("EC"));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException();
        }
    }

    public static ECDSAKeyFactoryJCA new384Instance() {
        try {
            return new ECDSAKeyFactoryJCA(P384_CURVE_NAME, KeyFactory.getInstance("EC"));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException();
        }
    }

    public PublicKey toPublicKey(byte[] compressed) throws InvalidKeySpecException {
        return toPublicKey(curve, keyFactory, compressed);
    }

    public PrivateKey toPrivateKey(byte[] compressed) throws InvalidKeySpecException {
        return toPrivateKey(curve, keyFactory, compressed);
    }

    public static PublicKey toP256PublicKey(byte[] compressed) throws InvalidKeySpecException {
        try {
            return toPublicKey(P256_CURVE_NAME, KeyFactory.getInstance("EC"), compressed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static PublicKey toP384PublicKey(byte[] compressed) throws InvalidKeySpecException {
        try {
            return toPublicKey(P384_CURVE_NAME, KeyFactory.getInstance("EC"), compressed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static PublicKey toP256PublicKey(KeyFactory keyFactory, byte[] compressed) throws InvalidKeySpecException {
        return toPublicKey(P256_CURVE_NAME, keyFactory, compressed);
    }

    public static PublicKey toP384PublicKey(KeyFactory keyFactory, byte[] compressed) throws InvalidKeySpecException {
        return toPublicKey(P384_CURVE_NAME, keyFactory, compressed);
    }

    public static PrivateKey toP256PrivateKey(byte[] compressed) throws InvalidKeySpecException {
        try {
            return toPrivateKey(P256_CURVE_NAME, KeyFactory.getInstance("EC"), compressed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static PrivateKey toP384PrivateKey(byte[] compressed) throws InvalidKeySpecException {
        try {
            return toPrivateKey(P384_CURVE_NAME, KeyFactory.getInstance("EC"), compressed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static PrivateKey toPrivateKey(String curveName, KeyFactory keyFactory, byte[] compressed)
            throws InvalidKeySpecException {
        try {

            var params = AlgorithmParameters.getInstance("EC");
            params.init(new ECGenParameterSpec(curveName));
            ECParameterSpec ecSpec = params.getParameterSpec(ECParameterSpec.class);

            // Raw private key is a big-endian scalar integer
            BigInteger s = new BigInteger(1, compressed);
            ECPrivateKeySpec spec = new ECPrivateKeySpec(s, ecSpec);

            return keyFactory.generatePrivate(spec);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        } catch (InvalidParameterSpecException e) {
            throw new InvalidKeySpecException(e);
        }
    }

    public static PublicKey toPublicKey(String curveName, KeyFactory keyFactory, byte[] compressed)
            throws InvalidKeySpecException {
        try {
            var params = AlgorithmParameters.getInstance("EC");
            params.init(new ECGenParameterSpec(curveName));
            ECParameterSpec ecSpec = params.getParameterSpec(ECParameterSpec.class);

            byte[] xBytes = new byte[compressed.length - 1];
            System.arraycopy(compressed, 1, xBytes, 0, xBytes.length);
            BigInteger x = new BigInteger(1, xBytes);

            BigInteger y = decompressNistY(x, compressed[0], ecSpec.getCurve());

            ECPoint point = new ECPoint(x, y);
            ECPublicKeySpec spec = new ECPublicKeySpec(point, ecSpec);
            return keyFactory.generatePublic(spec);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);

        } catch (InvalidParameterSpecException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private static BigInteger decompressNistY(BigInteger x, byte prefix, EllipticCurve curve) {
        BigInteger a = curve.getA();
        BigInteger b = curve.getB();
        BigInteger p = ((java.security.spec.ECFieldFp) curve.getField()).getP();

        // y^2 = x^3 + ax + b
        BigInteger rhs = x.multiply(x).multiply(x).add(a.multiply(x)).add(b).mod(p);
        BigInteger y = rhs.modPow(p.add(BigInteger.ONE).shiftRight(2), p);

        if (y.testBit(0) != (prefix == 0x03)) {
            y = p.subtract(y);
        }
        return y;
    }
}
