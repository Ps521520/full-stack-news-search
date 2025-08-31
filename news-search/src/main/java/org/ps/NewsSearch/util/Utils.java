package org.ps.NewsSearch.util;

import org.ps.NewsSearch.model.NewsContentDto;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;

public class Utils {

    private static final String AES = "AES";
    private static final String AES_GCM = "AES/GCM/NoPadding";
    private static final int TAG_LENGTH = 128;
    private static final int IV_LENGTH = 12;


    public static String decrypt(String base64CipherText, String masterKeyBase64) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(masterKeyBase64);
        SecretKeySpec key = new SecretKeySpec(keyBytes, AES);

        byte[] ct = Base64.getDecoder().decode(base64CipherText);
        byte[] iv = Arrays.copyOfRange(ct, 0, IV_LENGTH);
        byte[] cipherText = Arrays.copyOfRange(ct, IV_LENGTH, ct.length);

        Cipher cipher = Cipher.getInstance(AES_GCM);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        byte[] plain = cipher.doFinal(cipherText);
        return new String(plain, StandardCharsets.UTF_8);
    }

    public static List<NewsContentDto> dedupeByUrlAndTitle(List<NewsContentDto> items) {
        Map<String, NewsContentDto> seen = new HashMap<>();
        for (NewsContentDto eachNews : items) {
            String key = (eachNews.getUrl() != null ? eachNews.getUrl() : "") + "::" + normalize(eachNews.getTitle());
            if (!seen.containsKey(key)) seen.put(key, eachNews);
        }
        return new ArrayList<>(seen.values());
    }

    private static String normalize(String content) {
        if (content == null) return "";
        return Normalizer.normalize(content, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "")
                .replaceAll("\\s+", " ")
                .toLowerCase()
                .trim();
    }

}
