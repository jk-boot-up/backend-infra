package com.jk.explore.infra.jwt;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** A way to stamp a text, and to check a stamp. The names are those of the JWT standard. */
interface Stamp {

    String name();

    String stamp(String text) throws GeneralSecurityException;

    boolean isGenuine(String text, String stamp) throws GeneralSecurityException;

    /** One secret for stamping and for checking. Whoever can check can also stamp. */
    static Stamp oneSecret(byte[] secret) {
        return new Stamp() {
            @Override
            public String name() {
                return "HS256";
            }

            @Override
            public String stamp(String text) throws GeneralSecurityException {
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(secret, "HmacSHA256"));
                return Pass.encode(mac.doFinal(text.getBytes(StandardCharsets.UTF_8)));
            }

            @Override
            public boolean isGenuine(String text, String stamp) throws GeneralSecurityException {
                return MessageDigest.isEqual(stamp(text).getBytes(StandardCharsets.UTF_8), stamp.getBytes(StandardCharsets.UTF_8));
            }
        };
    }

    /** Two keys: a private one that stamps, and a public one that can only check. The private one may be missing. */
    static Stamp twoKeys(PublicKey checking, PrivateKey stamping) {
        return new Stamp() {
            @Override
            public String name() {
                return "ES256";
            }

            @Override
            public String stamp(String text) throws GeneralSecurityException {
                if (stamping == null) {
                    throw new GeneralSecurityException("this key can only check");
                }
                Signature signature = Signature.getInstance("SHA256withECDSAinP1363Format");
                signature.initSign(stamping);
                signature.update(text.getBytes(StandardCharsets.UTF_8));
                return Pass.encode(signature.sign());
            }

            @Override
            public boolean isGenuine(String text, String stamp) throws GeneralSecurityException {
                byte[] bytes = Base64.getUrlDecoder().decode(stamp);
                if (bytes.length != 64) {
                    return false;
                }
                Signature signature = Signature.getInstance("SHA256withECDSAinP1363Format");
                signature.initVerify(checking);
                signature.update(text.getBytes(StandardCharsets.UTF_8));
                return signature.verify(bytes);
            }
        };
    }

    static KeyPair newKeys() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        return generator.generateKeyPair();
    }
}
