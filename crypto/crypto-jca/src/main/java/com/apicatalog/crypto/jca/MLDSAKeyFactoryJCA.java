package com.apicatalog.crypto.jca;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

public final class MLDSAKeyFactoryJCA {

    private static final String ALGORITHM = "ML-DSA-44";

    // NIST FIPS 204 Standard OIDs
    // ML-DSA-44: 2.16.840.1.101.3.4.3.17
    private static final byte[] OID_ML_DSA_44 = { 0x06, 0x09, 0x60, (byte) 0x86, 0x48, 0x01, 0x65, 0x03, 0x04, 0x03,
            0x11 };
    // ML-DSA-65: 2.16.840.1.101.3.4.3.18
    private static final byte[] OID_ML_DSA_65 = { 0x06, 0x09, 0x60, (byte) 0x86, 0x48, 0x01, 0x65, 0x03, 0x04, 0x03,
            0x12 };
    // ML-DSA-87: 2.16.840.1.101.3.4.3.19
    private static final byte[] OID_ML_DSA_87 = { 0x06, 0x09, 0x60, (byte) 0x86, 0x48, 0x01, 0x65, 0x03, 0x04, 0x03,
            0x13 };

    private final KeyFactory keyFactory;

    private MLDSAKeyFactoryJCA(KeyFactory keyFactory) {
        this.keyFactory = keyFactory;
    }

    public static MLDSAKeyFactoryJCA new44Instance() {
        try {
            return new MLDSAKeyFactoryJCA(KeyFactory.getInstance(ALGORITHM));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException();
        }
    }

    public PublicKey toPublicKey(byte[] compressed) throws InvalidKeySpecException {
        return to44PublicKey(keyFactory, compressed);
    }

    public PrivateKey toPrivateKey(byte[] compressed) throws InvalidKeySpecException {
        return to44PrivateKey(keyFactory, compressed);
    }

    /**
     * Converts a raw ML-DSA public key into a JCA PublicKey instance.
     *
     * @param keyFactory   the KeyFactory to generate the public key
     * @param rawPublicKey the raw byte array of the public key
     * @return the generated PublicKey instance
     * @throws InvalidKeySpecException if the provided raw key is invalid or
     *                                 unsupported
     */
    public static PublicKey to44PublicKey(KeyFactory keyFactory, byte[] rawPublicKey) throws InvalidKeySpecException {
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

        return keyFactory.generatePublic(keySpec);
    }

    public static PrivateKey to44PrivateKey(KeyFactory keyFactory, byte[] privateKey) throws InvalidKeySpecException {
        try {
            var oid = switch (privateKey.length) {
            case 2560 -> OID_ML_DSA_44;
            case 4032 -> OID_ML_DSA_65;
            case 4896 -> OID_ML_DSA_87;
            default -> throw new IllegalArgumentException("Unsupported key length: " + privateKey.length);
            };

            // 1. Construct AlgorithmIdentifier: SEQUENCE(OID)
            var algId = new ByteArrayOutputStream();
            algId.write(0x30);
            algId.write(oid.length);
            algId.write(oid);

            // 2. Construct PrivateKey (Double-wrapped OCTET STRING)
            // The KeyFactory expects: OCTET STRING( OCTET STRING( rawBytes ) )
            var innerKey = new ByteArrayOutputStream();
            innerKey.write(0x04); // Inner OCTET STRING tag
            writeDerLength(innerKey, privateKey.length);
            innerKey.write(privateKey);

            var outerKey = new ByteArrayOutputStream();
            outerKey.write(0x04); // Outer OCTET STRING tag
            writeDerLength(outerKey, innerKey.size());
            outerKey.write(innerKey.toByteArray());

            // 3. Construct final PrivateKeyInfo: SEQUENCE(Version, AlgId, OuterKey)
            var version = new byte[] { 0x02, 0x01, 0x00 }; // INTEGER 0
            int totalLen = version.length + algId.size() + outerKey.size();

            var pkcs8 = new ByteArrayOutputStream();
            pkcs8.write(0x30); // SEQUENCE
            writeDerLength(pkcs8, totalLen);
            pkcs8.write(version);
            pkcs8.write(algId.toByteArray());
            pkcs8.write(outerKey.toByteArray());

            return keyFactory.generatePrivate(new PKCS8EncodedKeySpec(pkcs8.toByteArray()));

        } catch (IOException e) {
            throw new InvalidKeySpecException(e);
        }
    }

    private static void writeDerLength(ByteArrayOutputStream out, int length) throws IOException {
        if (length < 128) {
            out.write(length);
        } else {
            // Long form length
            int size = (length > 255) ? 2 : 1;
            out.write(0x80 | size);
            if (size == 2)
                out.write((length >> 8) & 0xFF);
            out.write(length & 0xFF);
        }
    }
}