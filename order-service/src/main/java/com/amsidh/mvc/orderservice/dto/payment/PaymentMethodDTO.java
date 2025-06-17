package com.amsidh.mvc.orderservice.dto.payment;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = CreditCardDTO.class, name = "credit_card"),
        @JsonSubTypes.Type(value = PayPalDTO.class, name = "paypal")
})
public interface PaymentMethodDTO {
    String getType();
}