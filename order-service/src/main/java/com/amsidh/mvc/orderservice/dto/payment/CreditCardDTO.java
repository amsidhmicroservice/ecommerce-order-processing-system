package com.amsidh.mvc.orderservice.dto.payment;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class CreditCardDTO implements PaymentMethodDTO {
    private final String paymentToken;
    private final String last4Digits;
    private final String cardBrand;
    private final int expiryMonth;
    private final int expiryYear;

    @JsonCreator
    public CreditCardDTO(
            @JsonProperty("paymentToken") String paymentToken,
            @JsonProperty("last4Digits") String last4Digits,
            @JsonProperty("cardBrand") String cardBrand,
            @JsonProperty("expiryMonth") int expiryMonth,
            @JsonProperty("expiryYear") int expiryYear) {
        this.paymentToken = paymentToken;
        this.last4Digits = last4Digits;
        this.cardBrand = cardBrand;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
    }

    @Override public String getType() { return "credit_card"; }

    // Getters
    public String getPaymentToken() { return paymentToken; }
    public String getLast4Digits() { return last4Digits; }
    public String getCardBrand() { return cardBrand; }
    public int getExpiryMonth() { return expiryMonth; }
    public int getExpiryYear() { return expiryYear; }
}