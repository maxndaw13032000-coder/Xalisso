package com.samatontine.xalisso.features.payment.service;

import com.samatontine.xalisso.domain.Transaction;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class PaymentReceiptService {

    private static final DateTimeFormatter RECEIPT_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.of("UTC"));

    public String generateReceiptNumber(Transaction transaction) {
        return "XLS-" + transaction.getId() + "-" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneId.of("UTC")).format(transaction.getPaidAt());
    }

    public String generateReceiptContent(Transaction transaction) {
        String paidAt = transaction.getPaidAt() == null ? "" : RECEIPT_DATE_FORMAT.format(transaction.getPaidAt());
        return """
            <html>
              <body>
                <h1>Recu de paiement Xalisso</h1>
                <p><strong>Numero:</strong> %s</p>
                <p><strong>Reference:</strong> %s</p>
                <p><strong>Operateur:</strong> %s</p>
                <p><strong>Montant:</strong> %s FCFA</p>
                <p><strong>Statut:</strong> %s</p>
                <p><strong>Date:</strong> %s UTC</p>
              </body>
            </html>
            """.formatted(
                nullToEmpty(transaction.getReceiptNumber()),
                nullToEmpty(transaction.getReference()),
                transaction.getOperator(),
                transaction.getContributionAmount(),
                transaction.getStatus(),
                paidAt
            );
    }

    public String generateWhatsappMessage(Transaction transaction) {
        return """
            Paiement Xalisso confirme.
            Recu: %s
            Reference: %s
            Montant: %s FCFA
            Operateur: %s
            Date: %s UTC
            """.formatted(
                nullToEmpty(transaction.getReceiptNumber()),
                nullToEmpty(transaction.getReference()),
                transaction.getContributionAmount(),
                transaction.getOperator(),
                transaction.getPaidAt() == null ? "" : RECEIPT_DATE_FORMAT.format(transaction.getPaidAt())
            );
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
