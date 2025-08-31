package org.ps.NewsSearch.util;

import org.junit.jupiter.api.Test;
import org.ps.NewsSearch.model.NewsContentDto;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UtilsTest {

    private static final String AES = "AES";
    private static final String AES_GCM = "AES/GCM/NoPadding";
    private static final int TAG_LENGTH = 128;
    private static final int IV_LENGTH = 12;

    @Test
    void shouldReturnOriginalText() throws Exception {
        String originalText = "TestString";

        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i;
        }
        String masterKeyBase64 = Base64.getEncoder().encodeToString(keyBytes);

        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, AES);
        byte[] iv = new byte[IV_LENGTH];
        for (int i = 0; i < iv.length; i++) {
            iv[i] = (byte) (i + 1);
        }

        Cipher cipher = Cipher.getInstance(AES_GCM);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, spec);
        byte[] cipherText = cipher.doFinal(originalText.getBytes(StandardCharsets.UTF_8));

        byte[] combined = new byte[iv.length + cipherText.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(cipherText, 0, combined, iv.length, cipherText.length);

        String base64CipherText = Base64.getEncoder().encodeToString(combined);

        String decrypted = Utils.decrypt(base64CipherText, masterKeyBase64);
        assertThat(decrypted).isEqualTo(originalText);
    }

    @Test
    void shouldRemoveDuplicates() {
        NewsContentDto n1 = new NewsContentDto();
        n1.setUrl("https://example.com/1");
        n1.setTitle("Breaking News");

        NewsContentDto n2 = new NewsContentDto();
        n2.setUrl("https://example.com/1");
        n2.setTitle("Breaking   News");

        NewsContentDto n3 = new NewsContentDto();
        n3.setUrl(" https://example.com/2");
        n3.setTitle("Another Story");

        List<NewsContentDto> result = Utils.dedupeByUrlAndTitle(List.of(n1, n2, n3));

        assertThat(result)
                .hasSize(2)
                .containsExactlyInAnyOrder(n1, n3);
    }

    @Test
    void shouldHandleNullsGracefully() {
        NewsContentDto n1 = new NewsContentDto();
        n1.setUrl(null);
        n1.setTitle(null);

        NewsContentDto n2 = new NewsContentDto();
        n2.setUrl(null);
        n2.setTitle(null);

        List<NewsContentDto> result = Utils.dedupeByUrlAndTitle(List.of(n1, n2));

        assertThat(result)
                .hasSize(1)
                .containsExactly(n1);
    }
}
