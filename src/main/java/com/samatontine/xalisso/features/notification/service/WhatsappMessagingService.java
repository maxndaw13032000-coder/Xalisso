package com.samatontine.xalisso.features.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WhatsappMessagingService {

    private static final Logger LOG = LoggerFactory.getLogger(WhatsappMessagingService.class);

    private final RestTemplate restTemplate;

    @Value("${xalisso.whatsapp.api-url:https://graph.facebook.com/v25.0/1152475637948630/messages}")
    private String whatsappApiUrl;

    @Value("${xalisso.whatsapp.access-token:}")
    private String whatsappAccessToken;

    public WhatsappMessagingService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void sendText(String indicative, String phoneNumber, String message) {
        if (whatsappAccessToken.isBlank()) {
            throw new IllegalStateException(
                "WhatsApp access token is not configured. Set xalisso.whatsapp.access-token or XALISSO_WHATSAPP_ACCESS_TOKEN."
            );
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(whatsappAccessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String number = normalizePhoneNumber(indicative, phoneNumber);
        String payload = String.format(
            "{\"messaging_product\":\"whatsapp\",\"to\":\"%s\",\"type\":\"text\",\"text\":{\"body\":\"%s\"}}",
            escapeJson(number),
            escapeJson(message)
        );

        restTemplate.postForEntity(whatsappApiUrl, new HttpEntity<>(payload, headers), String.class);
        LOG.debug("WhatsApp message sent to {}", number);
    }

    private String normalizePhoneNumber(String indicative, String phoneNumber) {
        return (indicative == null ? "" : indicative.replace("+", "")) + phoneNumber;
    }

    private String escapeJson(String value) {
        return value == null
            ? ""
            : value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
