package com.apicatalog.crypto.bc;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Provider;
import java.security.PublicKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECPrivateKeySpec;
import java.security.spec.ECPublicKeySpec;
import java.security.spec.InvalidKeySpecException;

import org.bouncycastle.crypto.params.ECDomainParameters;
import org.bouncycastle.crypto.params.ECPrivateKeyParameters;
import org.bouncycastle.jce.ECNamedCurveTable;
import org.bouncycastle.jce.ECPointUtil;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jce.spec.ECNamedCurveSpec;

public class ECDSAKeyFactoryBC {

    private static final String EC_ALGORITHM = "EC";
    private static final String P256_CURVE_NAME = "secp256r1";
    private static final String P384_CURVE_NAME = "secp384r1";

    private static final Provider BC_PROVIDER = new BouncyCastleProvider();

    public static PublicKey toP256PublicKey(byte[] compressed) throws InvalidKeySpecException {
        try {
            return toPublicKey(P256_CURVE_NAME, KeyFactory.getInstance("EC", new BouncyCastleProvider()), compressed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static PublicKey toP284PublicKey(byte[] compressed) throws InvalidKeySpecException {
        try {
            return toPublicKey(P384_CURVE_NAME, KeyFactory.getInstance("EC", new BouncyCastleProvider()), compressed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static PublicKey toPublicKey(String curve, KeyFactory keyFactory, byte[] compressed)
            throws InvalidKeySpecException {

        var spec = ECNamedCurveTable.getParameterSpec(curve);
        var params = new ECNamedCurveSpec(curve, spec.getCurve(), spec.getG(), spec.getN(), spec.getH());
        var point = ECPointUtil.decodePoint(params.getCurve(), compressed);
        var pubKeySpec = new ECPublicKeySpec(point, params);

        return (ECPublicKey) keyFactory.generatePublic(pubKeySpec);
    }

    public static PrivateKey toPrivateKey(String curve, KeyFactory keyFactory, byte[] compressed)
            throws InvalidKeySpecException {
        if (compressed == null || compressed.length == 0) {
            throw new InvalidKeySpecException("Empty private key");
        }
        var params = ECNamedCurveTable.getParameterSpec(curve);
        if (params == null) {
            throw new InvalidKeySpecException("Unknown curve: " + curve);
        }
        var d = new BigInteger(1, compressed);
        var n = params.getN();
        if (d.signum() <= 0 || d.compareTo(n) >= 0) {
            throw new InvalidKeySpecException("Private key out of range");
        }
        var spec = new ECNamedCurveSpec(curve, params.getCurve(), params.getG(), n, params.getH());
        return keyFactory.generatePrivate(new ECPrivateKeySpec(d, spec));
    }

    public static ECPrivateKeyParameters toPrivateKeyParams(String curve, byte[] compressed)
            throws InvalidKeySpecException {

        var spec = ECNamedCurveTable.getParameterSpec(curve);

        var params = new ECDomainParameters(
                spec.getCurve(),
                spec.getG(),
                spec.getN(),
                spec.getH());

        return new ECPrivateKeyParameters(new BigInteger(1, compressed), params);
    }
}
