package com.samatontine.xalisso.features.payment.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.samatontine.xalisso.domain.Notification;
import com.samatontine.xalisso.domain.Tontine;
import com.samatontine.xalisso.domain.Transaction;
import com.samatontine.xalisso.domain.UserProfile;
import com.samatontine.xalisso.domain.enumeration.Operator;
import com.samatontine.xalisso.domain.enumeration.Status;
import com.samatontine.xalisso.domain.enumeration.Type;
import com.samatontine.xalisso.features.notification.repository.NotificationRepository;
import com.samatontine.xalisso.features.notification.service.WhatsappMessagingService;
import com.samatontine.xalisso.features.payment.dto.PaymentInitiationRequest;
import com.samatontine.xalisso.features.payment.dto.PaymentInitiationResponse;
import com.samatontine.xalisso.features.payment.dto.PaymentWebhookResult;
import com.samatontine.xalisso.features.tontine.repository.TontineRepository;
import com.samatontine.xalisso.features.transaction.repository.TransactionRepository;
import com.samatontine.xalisso.features.user_profile.repository.UserProfileRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@Transactional
public class PaymentService {

    private static final Logger LOG = LoggerFactory.getLogger(PaymentService.class);

    private final TransactionRepository transactionRepository;
    private final UserProfileRepository userProfileRepository;
    private final TontineRepository tontineRepository;
    private final NotificationRepository notificationRepository;
    private final PaymentReceiptService paymentReceiptService;
    private final WhatsappMessagingService whatsappMessagingService;
    private final ObjectMapper objectMapper;

    public PaymentService(
        TransactionRepository transactionRepository,
        UserProfileRepository userProfileRepository,
        TontineRepository tontineRepository,
        NotificationRepository notificationRepository,
        PaymentReceiptService paymentReceiptService,
        WhatsappMessagingService whatsappMessagingService,
        ObjectMapper objectMapper
    ) {
        this.transactionRepository = transactionRepository;
        this.userProfileRepository = userProfileRepository;
        this.tontineRepository = tontineRepository;
        this.notificationRepository = notificationRepository;
        this.paymentReceiptService = paymentReceiptService;
        this.whatsappMessagingService = whatsappMessagingService;
        this.objectMapper = objectMapper;
    }

    public PaymentInitiationResponse initiatePayment(PaymentInitiationRequest request) {
        UserProfile sender = userProfileRepository
            .findById(request.getSenderId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sender profile not found"));

        Transaction transaction = new Transaction()
            .reference(generateReference(request.getOperator()))
            .contributionAmount(request.getAmount())
            .operator(request.getOperator())
            .status(Status.PENDING)
            .createdAt(Instant.now())
            .sender(sender);

        if (request.getReceiverId() != null) {
            UserProfile receiver = userProfileRepository
                .findById(request.getReceiverId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Receiver profile not found"));
            transaction.receiver(receiver);
        }

        if (request.getTontineId() != null) {
            Tontine tontine = tontineRepository
                .findById(request.getTontineId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tontine not found"));
            transaction.addTontine(tontine);
        }

        transaction = transactionRepository.save(transaction);
        return new PaymentInitiationResponse(
            transaction.getId(),
            transaction.getReference(),
            transaction.getContributionAmount(),
            transaction.getOperator(),
            transaction.getStatus()
        );
    }

    public PaymentWebhookResult handleWebhook(Operator operator, String rawPayload) {
        JsonNode payload = parse(rawPayload);
        String reference = firstText(payload, "reference", "transaction_reference", "merchant_reference", "external_reference");
        String eventId = firstText(payload, "event_id", "eventId", "id", "webhook_id");
        String providerPaymentId = firstText(payload, "payment_id", "paymentId", "transaction_id", "provider_payment_id");
        Status status = mapStatus(firstText(payload, "status", "state", "payment_status"));
        BigDecimal amount = firstDecimal(payload, "amount", "amount_total", "total_amount");

        if (reference == null || reference.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Webhook payload does not contain a payment reference");
        }

        if (eventId != null && transactionRepository.existsByWebhookEventId(eventId)) {
            return new PaymentWebhookResult(reference, status, true);
        }

        Transaction transaction = transactionRepository
            .findByReference(reference)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found for reference " + reference));

        if (transaction.getOperator() != operator) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Webhook operator does not match transaction operator");
        }

        if (amount != null && transaction.getContributionAmount().compareTo(amount) != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Webhook amount does not match transaction amount");
        }

        transaction.webhookEventId(eventId).providerPaymentId(providerPaymentId).status(status);
        if (status == Status.DONE && transaction.getPaidAt() == null) {
            transaction.paidAt(Instant.now());
            transaction.receiptNumber(paymentReceiptService.generateReceiptNumber(transaction));
            transaction.receiptContent(paymentReceiptService.generateReceiptContent(transaction));
            createPaymentNotification(transaction);
            sendReceiptByWhatsapp(transaction);
        }

        transactionRepository.save(transaction);
        return new PaymentWebhookResult(reference, status, false);
    }

    private String generateReference(Operator operator) {
        return "XLS-" + operator.name() + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 18).toUpperCase(Locale.ROOT);
    }

    private JsonNode parse(String rawPayload) {
        try {
            return objectMapper.readTree(rawPayload);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid webhook JSON payload", e);
        }
    }

    private Status mapStatus(String status) {
        if (status == null) {
            return Status.PENDING;
        }
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (normalized.equals("SUCCESS") || normalized.equals("SUCCEEDED") || normalized.equals("COMPLETED") || normalized.equals("DONE") || normalized.equals("PAID")) {
            return Status.DONE;
        }
        if (normalized.equals("FAILED") || normalized.equals("ERROR") || normalized.equals("CANCELLED") || normalized.equals("CANCELED") || normalized.equals("EXPIRED")) {
            return Status.ERROR;
        }
        return Status.PENDING;
    }

    private String firstText(JsonNode payload, String... names) {
        for (String name : names) {
            JsonNode value = payload.findValue(name);
            if (value != null && !value.isNull() && !value.asText().isBlank()) {
                return value.asText();
            }
        }
        return null;
    }

    private BigDecimal firstDecimal(JsonNode payload, String... names) {
        String value = firstText(payload, names);
        return value == null ? null : new BigDecimal(value);
    }

    private void createPaymentNotification(Transaction transaction) {
        if (transaction.getSender() == null) {
            return;
        }
        Notification notification = new Notification()
            .title("Paiement confirme")
            .content("Votre paiement " + transaction.getReference() + " de " + transaction.getContributionAmount() + " FCFA est confirme.")
            .type(Type.IN_APP)
            .isRead(false)
            .createdAt(Instant.now());
        notification.addUser(transaction.getSender());
        notificationRepository.save(notification);
    }

    private void sendReceiptByWhatsapp(Transaction transaction) {
        UserProfile sender = transaction.getSender();
        if (sender == null) {
            return;
        }
        try {
            whatsappMessagingService.sendText(
                sender.getIndicative(),
                sender.getPhoneNumber(),
                paymentReceiptService.generateWhatsappMessage(transaction)
            );
        } catch (RuntimeException e) {
            LOG.warn("Payment {} was confirmed but WhatsApp receipt could not be sent", transaction.getReference(), e);
        }
    }
}
