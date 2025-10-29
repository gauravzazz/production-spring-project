package com.example.service;

import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.net.ssl.SSLContext;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * This service contains Java 8 specific security code that will break or become insecure
 * when migrating to higher Java versions due to deprecated algorithms and security changes.
 */
@Service
public class LegacySecurityService {

    /**
     * BREAKING CHANGE: SHA1PRNG algorithm is deprecated and less secure in Java 9+
     * Should be replaced with stronger algorithms like SHA256PRNG or NativePRNG.
     * This may cause security warnings or failures in stricter security environments.
     */
    public SecureRandom createLegacySecureRandom() {
        try {
            // SHA1PRNG is deprecated and should be replaced with stronger algorithms
            return SecureRandom.getInstance("SHA1PRNG");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Legacy secure random algorithm not available", e);
        }
    }

    /**
     * BREAKING CHANGE: DES encryption is deprecated and insecure
     * Will be disabled by default in Java 17+ and cause runtime exceptions.
     * Should be replaced with AES or other modern encryption algorithms.
     */
    public Cipher createLegacyDESCipher() {
        try {
            // DES is deprecated and disabled by default in Java 17+
            return Cipher.getInstance("DES/ECB/PKCS5Padding");
        } catch (Exception e) {
            throw new RuntimeException("Legacy DES cipher not available", e);
        }
    }

    /**
     * BREAKING CHANGE: MD5 hash algorithm is deprecated and insecure
     * Will generate security warnings and may be disabled in future versions.
     * Should be replaced with SHA-256 or stronger hash algorithms.
     */
    public java.security.MessageDigest createLegacyMD5Digest() {
        try {
            // MD5 is deprecated and insecure, should use SHA-256 or stronger
            return java.security.MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Legacy MD5 digest not available", e);
        }
    }

    /**
     * BREAKING CHANGE: SSLv3 and TLSv1.0 protocols are deprecated and disabled
     * Will cause runtime exceptions in Java 11+ due to security restrictions.
     * Should be replaced with TLS 1.2 or higher.
     */
    public SSLContext createLegacySSLContext() {
        try {
            // TLSv1.0 is deprecated and disabled by default in Java 11+
            return SSLContext.getInstance("TLSv1");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Legacy SSL context not available", e);
        }
    }

    /**
     * BREAKING CHANGE: RC4 cipher is deprecated and insecure
     * Will be disabled by default in Java 17+ and cause runtime exceptions.
     * Should be replaced with AES or other modern encryption algorithms.
     */
    public Cipher createLegacyRC4Cipher() {
        try {
            // RC4 is deprecated and disabled by default in Java 17+
            return Cipher.getInstance("RC4");
        } catch (Exception e) {
            throw new RuntimeException("Legacy RC4 cipher not available", e);
        }
    }

    /**
     * BREAKING CHANGE: Using deprecated security properties
     * These properties may not be available or may have different behavior in newer Java versions.
     */
    public void configureLegacySecurity() {
        // These security properties may not work the same way in newer Java versions
        System.setProperty("jdk.tls.disabledAlgorithms", "");
        System.setProperty("jdk.certpath.disabledAlgorithms", "");
        
        // This property was changed in Java 11+ and may cause security issues
        System.setProperty("jdk.tls.legacyAlgorithms", "K_NULL, C_NULL, M_NULL");
    }

    /**
     * BREAKING CHANGE: Using weak key sizes that are deprecated
     * Will generate warnings or failures in stricter security environments of newer Java versions.
     */
    public javax.crypto.KeyGenerator createWeakKeyGenerator() {
        try {
            javax.crypto.KeyGenerator keyGen = javax.crypto.KeyGenerator.getInstance("AES");
            // 128-bit keys may be considered weak in future versions, should use 256-bit
            keyGen.init(128);
            return keyGen;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Key generator not available", e);
        }
    }

    /**
     * BREAKING CHANGE: Using deprecated certificate validation approach
     * This approach bypasses security checks and will be restricted in newer Java versions.
     */
    public void disableCertificateValidation() {
        try {
            // This approach to disable certificate validation is deprecated and dangerous
            javax.net.ssl.TrustManager[] trustAllCerts = new javax.net.ssl.TrustManager[] {
                new javax.net.ssl.X509TrustManager() {
                    public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                        return null;
                    }
                    public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
                        // This bypasses security and will be restricted in newer versions
                    }
                    public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
                        // This bypasses security and will be restricted in newer versions
                    }
                }
            };

            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            javax.net.ssl.HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
        } catch (Exception e) {
            throw new RuntimeException("Failed to disable certificate validation", e);
        }
    }
}