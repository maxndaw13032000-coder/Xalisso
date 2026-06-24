package com.samatontine.xalisso.features.payment.controller;

import com.samatontine.xalisso.domain.enumeration.Operator;
import com.samatontine.xalisso.features.payment.dto.PaymentInitiationRequest;
import com.samatontine.xalisso.features.payment.dto.PaymentInitiationResponse;
import com.samatontine.xalisso.features.payment.dto.PaymentWebhookResult;
import com.samatontine.xalisso.features.payment.service.PaymentService;
import com.samatontine.xalisso.features.payment.service.WebhookSignatureVerifier;
import com.samatontine.xalisso.features.transaction.dto.TransactionDTO;
import com.samatontine.xalisso.features.transaction.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payments")
public class PaymentResource {

    private final PaymentService paymentService;
    private final TransactionService transactionService;
    private final WebhookSignatureVerifier webhookSignatureVerifier;

    public PaymentResource(
        PaymentService paymentService,
        TransactionService transactionService,
        WebhookSignatureVerifier webhookSignatureVerifier
    ) {
        this.paymentService = paymentService;
        this.transactionService = transactionService;
        this.webhookSignatureVerifier = webhookSignatureVerifier;
    }

    @PostMapping("/initiate")
    public PaymentInitiationResponse initiatePayment(@Valid @RequestBody PaymentInitiationRequest request) {
        return paymentService.initiatePayment(request);
    }

    @PostMapping("/webhooks/wave")
    public PaymentWebhookResult receiveWaveWebhook(
        @RequestBody String payload,
        @RequestHeader(value = "Wave-Signature", required = false) String waveSignature,
        @RequestHeader(value = "X-Wave-Signature", required = false) String xWaveSignature
    ) {
        verifySignature(Operator.WAVE, payload, waveSignature != null ? waveSignature : xWaveSignature);
        return paymentService.handleWebhook(Operator.WAVE, payload);
    }

    @PostMapping("/webhooks/orange-money")
    public PaymentWebhookResult receiveOrangeMoneyWebhook(
        @RequestBody String payload,
        @RequestHeader(value = "Orange-Signature", required = false) String orangeSignature,
        @RequestHeader(value = "X-Orange-Signature", required = false) String xOrangeSignature
    ) {
        verifySignature(Operator.ORANGE_MONEY, payload, orangeSignature != null ? orangeSignature : xOrangeSignature);
        return paymentService.handleWebhook(Operator.ORANGE_MONEY, payload);
    }

    @GetMapping(value = "/transactions/{id}/receipt", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> getReceipt(@PathVariable Long id) {
        TransactionDTO transaction = transactionService
            .findOne(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        if (transaction.getReceiptContent() == null || transaction.getReceiptContent().isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Receipt not generated yet");
        }
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"recu-" + transaction.getReference() + ".html\"")
            .body(transaction.getReceiptContent());
    }

    private void verifySignature(Operator operator, String payload, String signature) {
        if (!webhookSignatureVerifier.isValid(operator, payload, signature)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid webhook signature");
        }
    }
}
