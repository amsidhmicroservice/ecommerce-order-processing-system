package com.amsidh.mvc.orderservice.dto.payment;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class PayPalDTO implements PaymentMethodDTO {
    private final String paymentToken;
    private final String email;

    @JsonCreator
    public PayPalDTO(
            @JsonProperty("paymentToken") String paymentToken,
            @JsonProperty("email") String email) {
        this.paymentToken = paymentToken;
        this.email = email;
    }

    @Override public String getType() { return "paypal"; }

    // Getters
    public String getPaymentToken() { return paymentToken; }
    public String getEmail() { return email; }
}