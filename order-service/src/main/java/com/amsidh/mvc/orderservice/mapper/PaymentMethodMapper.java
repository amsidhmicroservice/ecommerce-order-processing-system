package com.amsidh.mvc.orderservice.mapper;

import com.amsidh.mvc.orderservice.dto.payment.*;
import com.amsidh.mvc.orderservice.entity.payment.*;

public class PaymentMethodMapper {
    public static PaymentMethodEntity toEntity(PaymentMethodDTO dto) {
        if (dto instanceof CreditCardDTO cc) {
            CreditCardEntity entity = new CreditCardEntity();
            entity.setType("credit_card");
            entity.setPaymentToken(cc.getPaymentToken());
            entity.setLast4Digits(cc.getLast4Digits());
            entity.setCardBrand(cc.getCardBrand());
            entity.setExpiryMonth(cc.getExpiryMonth());
            entity.setExpiryYear(cc.getExpiryYear());
            return entity;
        } else if (dto instanceof PayPalDTO pp) {
            PayPalEntity entity = new PayPalEntity();
            entity.setType("paypal");
            entity.setPaymentToken(pp.getPaymentToken());
            entity.setEmail(pp.getEmail());
            return entity;
        }
        throw new IllegalArgumentException("Unknown payment type: " + dto.getType());
    }
}