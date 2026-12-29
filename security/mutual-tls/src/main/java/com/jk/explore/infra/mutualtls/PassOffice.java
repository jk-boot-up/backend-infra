package com.jk.explore.infra.mutualtls;

import java.math.BigInteger;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.security.spec.ECGenParameterSpec;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.GeneralNames;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

/** Makes passes, which are called certificates. Whoever trusts this office trusts every pass that it has signed. */
final class PassOffice {

    private static final char[] NO_PASSWORD = new char[0];

    private final X500Name name;
    private final KeyPair keys = newKeys();
    private final X509Certificate own;

    PassOffice(String name) throws Exception {
        this.name = new X500Name("CN=" + name);
        this.own = sign(this.name, keys, 30, true);
    }

    /** A pass, and the private key that belongs to it. Only with the key can one prove that the pass is one's own. */
    record Pass(X509Certificate certificate, KeyPair keys) {
    }

    /** A pass for some days. A negative number makes one that has already run out. */
    Pass issue(String owner, int days) throws Exception {
        KeyPair ownersKeys = newKeys();
        return new Pass(sign(new X500Name("CN=" + owner), ownersKeys, days, false), ownersKeys);
    }

    private X509Certificate sign(X500Name owner, KeyPair ownersKeys, int days, boolean office) throws Exception {
        Instant now = Instant.now();
        JcaX509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(name, new BigInteger(120, new SecureRandom()),
                Date.from(now.minus(60, ChronoUnit.DAYS)), Date.from(now.plus(days, ChronoUnit.DAYS)), owner, ownersKeys.getPublic());
        builder.addExtension(Extension.basicConstraints, true, new BasicConstraints(office));
        builder.addExtension(Extension.subjectAlternativeName, false, new GeneralNames(new GeneralName(GeneralName.iPAddress, "127.0.0.1")));
        return new JcaX509CertificateConverter()
                .getCertificate(builder.build(new JcaContentSignerBuilder("SHA256withECDSA").build(keys.getPrivate())));
    }

    /** What one side needs to speak: its own pass, if it has one, and the office that it trusts. */
    static SSLContext equip(Pass own, PassOffice trusted) throws Exception {
        KeyManagerFactory mine = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        KeyStore wallet = emptyStore();
        if (own != null) {
            wallet.setKeyEntry("me", own.keys().getPrivate(), NO_PASSWORD, new X509Certificate[] {own.certificate()});
        }
        mine.init(wallet, NO_PASSWORD);
        KeyStore offices = emptyStore();
        offices.setCertificateEntry("office", trusted.own);
        TrustManagerFactory others = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        others.init(offices);
        SSLContext context = SSLContext.getInstance("TLSv1.3");
        context.init(mine.getKeyManagers(), others.getTrustManagers(), null);
        return context;
    }

    private static KeyStore emptyStore() throws Exception {
        KeyStore store = KeyStore.getInstance("PKCS12");
        store.load(null, null);
        return store;
    }

    private static KeyPair newKeys() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        return generator.generateKeyPair();
    }
}
