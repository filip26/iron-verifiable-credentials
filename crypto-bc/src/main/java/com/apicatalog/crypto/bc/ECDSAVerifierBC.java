package com.apicatalog.crypto.bc;

import java.io.IOException;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;

import org.bouncycastle.asn1.ASN1Encodable;
import org.bouncycastle.asn1.ASN1Integer;
import org.bouncycastle.asn1.DERSequence;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

/**
 * A verifier for ECDSA signatures utilizing the BouncyCastle provider. Supports
 * P-256 (secp256r1) and P-384 (secp384r1) curves.
 */
public final class ECDSAVerifierBC {

    private static ECDSAVerifierBC P256_VERIFIER = new ECDSAVerifierBC(
            "SHA256withECDSA",
            "secp256r1");

    private static ECDSAVerifierBC P384_VERIFIER = new ECDSAVerifierBC(
            "SHA384withECDSA",
            "secp384r1");

    private final String algorithm;
    private final String curve;

    private ECDSAVerifierBC(String algorithm, String curve) {
        this.algorithm = algorithm;
        this.curve = curve;
    }

    /**
     * Retrieves a verifier instance configured for the P-256 curve (secp256r1) and
     * SHA-256.
     *
     * @return a BCECDSAVerifier instance for P-256
     */
    public static ECDSAVerifierBC getP256Instance() {
        return P256_VERIFIER;
    }

    /**
     * Retrieves a verifier instance configured for the P-384 curve (secp384r1) and
     * SHA-384.
     *
     * @return a BCECDSAVerifier instance for P-384
     */
    public static ECDSAVerifierBC getP384Instance() {
        return P384_VERIFIER;
    }

    /**
     * Verifies the provided signature against the given data and public key.
     *
     * @param publicKey the raw bytes of the public key
     * @param data      the data that was signed
     * @param signature the raw signature bytes to verify
     * @return true if the signature is valid, false otherwise
     * @throws SignatureException  if a signature parsing or verification error
     *                             occurs
     * @throws InvalidKeyException if the provided public key is invalid
     */
    public boolean verify(final byte[] publicKey, final byte[] data, final byte[] signature)
            throws SignatureException, InvalidKeyException {

        try {
            var verifier = Signature.getInstance(algorithm, new BouncyCastleProvider());

            verifier.initVerify(ECDSAKeyFactoryBC.toPublicKey(curve, KeyFactory.getInstance("EC", new BouncyCastleProvider()), publicKey));

            verifier.update(data);

            return verifier.verify(toDerSignature(signature));

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);

        } catch (InvalidKeySpecException e) {
            throw new InvalidKeyException(e);

        } catch (IOException e) {
            throw new SignatureException(e);
        }
    }

    private static byte[] toDerSignature(final byte[] signature) throws IOException {

        if (signature == null) {
            throw new IllegalArgumentException("'signature' parameter must not be null.");
        }
        if (signature.length != 64 && signature.length != 96) {
            throw new IllegalArgumentException(
                    """
                    A signature length must be exactly 64 or 96 bytes long, but was %d bytes.
                    """.formatted(signature.length));
        }

        final byte[] rBytes = Arrays.copyOfRange(signature, 0, signature.length / 2);
        final byte[] sBytes = Arrays.copyOfRange(signature, signature.length / 2, signature.length);

        final BigInteger r = new BigInteger(1, rBytes);
        final BigInteger s = new BigInteger(1, sBytes);

        final DERSequence sequence = new DERSequence(new ASN1Encodable[] {
                new ASN1Integer(r),
                new ASN1Integer(s)
        });

        return sequence.getEncoded();
    }
}