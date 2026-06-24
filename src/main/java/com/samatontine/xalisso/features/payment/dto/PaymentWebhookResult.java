package com.samatontine.xalisso.features.payment.dto;

import com.samatontine.xalisso.domain.enumeration.Status;

public class PaymentWebhookResult {

    private String reference;
    private Status status;
    private boolean duplicate;

    public PaymentWebhookResult(String reference, Status status, boolean duplicate) {
        this.reference = reference;
        this.status = status;
        this.duplicate = duplicate;
    }

    public String getReference() {
        return reference;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isDuplicate() {
        return duplicate;
    }
}
