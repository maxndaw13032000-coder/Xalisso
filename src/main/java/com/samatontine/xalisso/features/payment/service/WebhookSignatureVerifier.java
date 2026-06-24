package com.samatontine.xalisso.features.payment.service;

import com.samatontine.xalisso.domain.enumeration.Operator;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class WebhookSignatureVerifier {

    @Value("${xalisso.payments.wave.webhook-secret:}")
    private String waveWebhookSecret;

    @Value("${xalisso.payments.orange-money.webhook-secret:}")
    private String orangeMoneyWebhookSecret;

    public boolean isValid(Operator operator, String payload, String providedSignature) {
        String secret = operator == Operator.WAVE ? waveWebhookSecret : orangeMoneyWebhookSecret;
        if (secret == null || secret.isBlank()) {
            return true;
        }
        if (providedSignature == null || providedSignature.isBlank()) {
            return false;
        }

        String normalizedSignature = providedSignature.replace("sha256=", "").trim();
        String expectedSignature = hmacSha256(payload, secret);
        return MessageDigest.isEqual(
            expectedSignature.getBytes(StandardCharsets.UTF_8),
            normalizedSignature.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String hmacSha256(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                hex.append(String.format("%02x", value));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Unable to verify webhook signature", e);
        }
    }
}
