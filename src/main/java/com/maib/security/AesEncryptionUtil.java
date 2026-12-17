package com.maib.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class AesEncryptionUtil {

	private static final String ALGORITHM = "AES";

	@Value("${maib.security.aes-secret-key}")
	private String secretkey;
	// this is a format that java's Cryptographic apis can use
	private SecretKeySpec secretKeySpec;

	@PostConstruct // this tells after creating this class beans, run this method
	public void init() {
		byte[] keyBytes = secretkey.getBytes(StandardCharsets.UTF_8);
		if (keyBytes.length != 32) {
			throw new IllegalArgumentException(
					"AES-256 secret key must be exactly 32 bytes (256 bits). Current length: " + keyBytes.length);
		}
		this.secretKeySpec = new SecretKeySpec(keyBytes, ALGORITHM);
	}

	public String encrypt(String plainText) {
		try {
			Cipher cipher = Cipher.getInstance(ALGORITHM);
			cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
			byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
			return Base64.getEncoder().encodeToString(encryptedBytes);
		} catch (Exception e) {
			throw new RuntimeException("Error while encrypting data with AES-256", e);
		}
	}

	public String decrypt(String encryptedText) {
		try {
			Cipher cipher = Cipher.getInstance(ALGORITHM);
			cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
			byte[] decodedBytes = Base64.getDecoder().decode(encryptedText);
			byte[] decryptedBytes = cipher.doFinal(decodedBytes);
			return new String(decryptedBytes, StandardCharsets.UTF_8);
		} catch (Exception e) {
			throw new RuntimeException("Error while decrypting data with AES-256", e);
		}
	}
}
