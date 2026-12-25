package com.apicatalog.crypto.bc;

import java.io.IOException;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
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

    private static final String P256_ALGORITHM = "SHA256withECDSA";
    private static final String P384_ALGORITHM = "SHA384withECDSA";

    private final BouncyCastleProvider provider;
    private final String algorithm;
    private final String curve;

    public ECDSAVerifierBC(BouncyCastleProvider provider, String algorithm, String curve) {
        this.provider = provider;
        this.algorithm = algorithm;
        this.curve = curve;
    }

    /**
     * Creates a new verifier instance configured for the P-256 curve (secp256r1)
     * and SHA-256.
     *
     * @param provider
     * @return a BCECDSAVerifier instance for P-256
     */
    public static ECDSAVerifierBC newP256Instance(BouncyCastleProvider provider) {
        return new ECDSAVerifierBC(
                provider,
                P256_ALGORITHM,
                ECDSAKeyFactoryBC.P256_CURVE_NAME);
    }

    /**
     * Creates a new verifier instance configured for the P-384 curve (secp384r1)
     * and SHA-384.
     * 
     * @param provider
     * @return a BCECDSAVerifier instance for P-384
     */
    public static ECDSAVerifierBC newP384Instance(BouncyCastleProvider provider) {
        return new ECDSAVerifierBC(
                provider,
                P384_ALGORITHM,
                ECDSAKeyFactoryBC.P384_CURVE_NAME);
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
    public boolean verify(byte[] publicKey, byte[] data, byte[] signature)
            throws SignatureException, InvalidKeyException {

        try {
            var verifier = Signature.getInstance(algorithm, provider);

            verifier.initVerify(ECDSAKeyFactoryBC.toPublicKey(
                    curve,
                    KeyFactory.getInstance("EC", provider),
                    publicKey));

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

    /**
     * Verifies the provided signature against the given data and public key.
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

        try {
            var verifier = Signature.getInstance(algorithm, provider);

            verifier.initVerify(publicKey);

            verifier.update(data);

            return verifier.verify(toDerSignature(signature));

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);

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