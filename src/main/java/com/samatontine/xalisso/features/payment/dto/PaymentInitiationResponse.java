package com.samatontine.xalisso.features.payment.dto;

import com.samatontine.xalisso.domain.enumeration.Operator;
import com.samatontine.xalisso.domain.enumeration.Status;
import java.math.BigDecimal;

public class PaymentInitiationResponse {

    private Long transactionId;
    private String reference;
    private BigDecimal amount;
    private Operator operator;
    private Status status;

    public PaymentInitiationResponse(Long transactionId, String reference, BigDecimal amount, Operator operator, Status status) {
        this.transactionId = transactionId;
        this.reference = reference;
        this.amount = amount;
        this.operator = operator;
        this.status = status;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public String getReference() {
        return reference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Operator getOperator() {
        return operator;
    }

    public Status getStatus() {
        return status;
    }
}
