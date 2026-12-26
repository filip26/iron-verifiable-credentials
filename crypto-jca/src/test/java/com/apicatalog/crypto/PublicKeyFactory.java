package com.apicatalog.crypto;

import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;

@FunctionalInterface
public interface PublicKeyFactory {

    PublicKey toPublicKey(byte[] raw) throws InvalidKeySpecException;

}
