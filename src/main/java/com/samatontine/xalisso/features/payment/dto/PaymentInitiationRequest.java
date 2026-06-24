package com.samatontine.xalisso.features.payment.dto;

import com.samatontine.xalisso.domain.enumeration.Operator;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PaymentInitiationRequest {

    @NotNull
    private BigDecimal amount;

    @NotNull
    private Operator operator;

    @NotNull
    private Long senderId;

    private Long receiverId;

    private Long tontineId;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Operator getOperator() {
        return operator;
    }

    public void setOperator(Operator operator) {
        this.operator = operator;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public Long getTontineId() {
        return tontineId;
    }

    public void setTontineId(Long tontineId) {
        this.tontineId = tontineId;
    }
}
