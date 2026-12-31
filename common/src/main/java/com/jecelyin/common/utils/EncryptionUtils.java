package com.jecelyin.common.utils;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class EncryptionUtils {
    
    private static final String HASH_ALGORITHM = "SHA-256";
    
    private static final String SECRET_KEY_ALGORITHM = "AES";
    
    private static final String ENCRYPT_KEY_ALGORITHM = "AES/CBC/NoPadding";
    
    private static final String ENCRYPT_DATA_ALGORITHM = "AES/CBC/PKCS5Padding";
    
    private static final int SECRET_KEY_SIZE = 128;
    
    public static final int SECRET_KEY_SIZE_BYTES = SECRET_KEY_SIZE / 8;
    
    private static final IvParameterSpec CBC_SALT_DATA =
            new IvParameterSpec(new byte[]{119, 111, -93, 2, -43, -12, 117, 82, 12, 40, 69, -34, 78, 86, -97, 95});
    
    private static final IvParameterSpec CBC_SALT_KEY =
            new IvParameterSpec(new byte[]{-84, 125, 61, 61, 95, -34, -112, -9, 7, 25, -42, 96, 11, 89, -101, -70});
    
    private EncryptionUtils() {
        
    }
    
    static byte[] rawKey(Class requester, String key) {
        return hash(getUTF8Bytes(requester.getName() + "/" + key));
    }
    
    public static byte[] genKey(byte[] keyBytes) {
        byte[] key = new byte[SECRET_KEY_SIZE_BYTES];
        for (int i = 0; i < keyBytes.length; i++) {
            key[i % SECRET_KEY_SIZE_BYTES] ^= keyBytes[i];
        }
        return key;
    }
    
    public static byte[] genPasswordKey(String password) {
        return genKey(hash(getUTF8Bytes(password)));
    }
    
    public static byte[] encryptKey(byte[] password, byte[] rawKey) {
        try {
            Cipher c = Cipher.getInstance(ENCRYPT_KEY_ALGORITHM);
            c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(password, SECRET_KEY_ALGORITHM), CBC_SALT_KEY);
            return c.doFinal(rawKey);
        }
        catch (Exception e) {
            throw new IllegalStateException(ENCRYPT_KEY_ALGORITHM + " is not available", e);
        }
    }
    
    public static byte[] dbKey(byte[] password, Class requester, String key) {
        return encryptKey(password, rawKey(requester, key));
    }
    
    public static byte[] decryptKey(byte[] password, byte[] encryptedKey) {
        try {
            Cipher c = Cipher.getInstance(ENCRYPT_KEY_ALGORITHM);
            c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(password, SECRET_KEY_ALGORITHM), CBC_SALT_KEY);
            return c.doFinal(encryptedKey);
        }
        catch (Exception e) {
            throw new IllegalStateException(ENCRYPT_KEY_ALGORITHM + " is not available", e);
        }
    }
    
    static byte[] encryptData(byte[] password, int size, byte[] data) {
        try {
            Cipher c = Cipher.getInstance(ENCRYPT_DATA_ALGORITHM);
            c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(password, SECRET_KEY_ALGORITHM), CBC_SALT_DATA);
            c.update(new byte[]{(byte)(size >> 24), (byte)(size >> 16), (byte)(size >> 8), (byte)(size)});
            return c.doFinal(data);
        }
        catch (Exception e) {
            throw new IllegalStateException(ENCRYPT_DATA_ALGORITHM + " is not available", e);
        }
    }
    
    public static byte[] encryptText(byte[] password, String text) {
        byte[] data = getUTF8Bytes(text);
        return encryptData(password, data.length, data);
    }
    
    static byte[] decryptData(byte[] password, byte[] encryptedData) {
        try {
            Cipher c = Cipher.getInstance(ENCRYPT_DATA_ALGORITHM);
            c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(password, SECRET_KEY_ALGORITHM), CBC_SALT_DATA);
            return c.doFinal(encryptedData);
        }
        catch (Exception e) {
            throw new IllegalStateException(ENCRYPT_DATA_ALGORITHM + " is not available", e);
        }
    }
    
    public static String decryptText(byte[] password, byte[] data) {
        byte[] plain = decryptData(password, data);
        int len = ((plain[0] & 0xff) << 24) + ((plain[1] & 0xff) << 16) + ((plain[2] & 0xff) << 8) + (plain[3] & 0xff);
        if (len < 0 || len > plain.length - 4) {
            throw new IllegalStateException("Unmatched password is used");
        }
        try {
            return new String(plain, 4, len, "UTF-8");
        }
        catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("UTF-8 is not available", e);
        }
    }
    
    public static byte[] getUTF8Bytes(String string) {
        try {
            return string.getBytes("UTF-8");
        }
        catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("UTF-8 encoding is not available", e);
        }
    }
    
    public static byte[] hash(byte[]... data) {
        try {
            MessageDigest h = MessageDigest.getInstance(HASH_ALGORITHM);
            for (byte[] d : data) {
                h.update(d);
            }
            return h.digest();
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("The hash algorithm " + HASH_ALGORITHM + " is not available", e);
        }
    }
}
