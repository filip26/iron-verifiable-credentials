package com.apicatalog.trust.proof;

import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.SignatureException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.apicatalog.security.AsymmetricVerifier;
import com.apicatalog.security.Digestor;

public class ProofVerifier {

    @FunctionalInterface
    public interface PublicKeyResolver {
        byte[] getPublicKey(String vm, String purpose, String algorithm, Instant timestamp);
    }

    Collection<String> proofTypes;
    PublicKeyResolver publicKeyResolver;
    Map<String, AsymmetricVerifier> signatureVerifiers;
    Digestor.Factory digestFactory;

    private ProofVerifier(
            Set<String> proofTypes,
            PublicKeyResolver publicKeyResolver,
            Map<String, AsymmetricVerifier> signatureVerifiers,
            Digestor.Factory digestFactory) {
        this.proofTypes = proofTypes;
        this.publicKeyResolver = publicKeyResolver;
        this.signatureVerifiers = signatureVerifiers;
        this.digestFactory = digestFactory;
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    public boolean verify(Proof proof) throws InvalidKeyException, SignatureException {

        Objects.requireNonNull(proof);

        if (proof.signature() == null) {
            return false;
        }

//FIXME
//        if (!proofTypes.contains(proof.type())) {
//            throw new IllegalArgumentException();
//        }

        var publicKey = publicKeyResolver.getPublicKey(
                proof.verificationMethod(),
                proof.purpose().uri(),
                proof.signature().algorithm(),
                Instant.now());

        return verify(proof, publicKey);
    }

    public boolean verify(Proof proof, byte[] publicKey) throws InvalidKeyException, SignatureException {

        Objects.requireNonNull(proof.signature());
        Objects.requireNonNull(proof.signature().algorithm());

        var asymmetricVerifier = signatureVerifiers.get(proof.signature().algorithm());

        Objects.requireNonNull(asymmetricVerifier);

        return verify(proof, publicKey, asymmetricVerifier);
    }

    public boolean verify(Proof proof, byte[] publicKey, AsymmetricVerifier verifier)
            throws InvalidKeyException, SignatureException {

        Objects.requireNonNull(proof);
        Objects.requireNonNull(publicKey);
        Objects.requireNonNull(verifier, "Asymmetric verifier for " + proof.signature().algorithm() + " is null.");

        if (proof.signature() == null) {
            return false;
        }

        return proof.signature().verify(verifier, digestFactory, publicKey);
    }

    public Collection<Result> verify(ProofCursor cursor, int max) {

        Objects.requireNonNull(cursor);

        if (!cursor.next()) {
            return null;
        }

        int count = 0;

        var results = new ArrayList<Result>();

        do {
            if (count++ == max) {
                throw new IllegalStateException();
            }

            if (!cursor.isAccepted()) {
                results.add(null);
                continue;
            }

            Proof proof = null;
            boolean verified = false;
            Exception error = null;

            try {
                proof = cursor.proof();
                verified = verify(proof);

            } catch (Exception e) {
                error = e;
            }

            results.add(new Result(proof, verified, error));

        } while (cursor.next());

        return results;
    }

    public static record Result(Proof proof, boolean verified, Exception error) {
    };

    public static class Builder {

        Set<String> proofTypes;
        Map<String, AsymmetricVerifier> verifiers;
        PublicKeyResolver resolver;
        Digestor.Factory digestor;

        private Builder() {
            this.proofTypes = new HashSet<>();
            this.verifiers = new HashMap<>();
        }

//TODO
//        public Builder proof(String proofType) {
//            proofTypes.add(proofType);
//            return this;
//        }

        public Builder publicKey(PublicKeyResolver resolver) {
            this.resolver = resolver;
            return this;
        }

        public Builder verifier(String publicKeyAlgorithm, AsymmetricVerifier verifier) {
            verifiers.put(publicKeyAlgorithm, verifier);
            return this;
        }

        public Builder digestor(Digestor.Factory digestFactory) {
            this.digestor = digestFactory;
            return this;
        }

        public ProofVerifier build() {

            if (proofTypes.isEmpty()) {
                throw new IllegalStateException();
            }
            if (resolver == null) {
                throw new IllegalStateException();
            }
            if (verifiers.isEmpty()) {
                throw new IllegalStateException();
            }

            return new ProofVerifier(
                    Set.copyOf(proofTypes),
                    resolver,
                    Map.copyOf(verifiers),
                    digestor);
                    //TODO
//                    digestor != null
//                            ? digestor
//                            : algo -> MessageDigest.getInstance(algo)::digest);
        }
    }
}
