package com.amsidh.mvc.orderservice.entity.payment;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@DynamoDbBean
public class CreditCardEntity extends PaymentMethodEntity {
    private String last4Digits;
    private String cardBrand;
    private int expiryMonth;
    private int expiryYear;

    @DynamoDbAttribute("last4Digits")
    public String getLast4Digits() { return last4Digits; }
    public void setLast4Digits(String last4Digits) { this.last4Digits = last4Digits; }

    @DynamoDbAttribute("cardBrand")
    public String getCardBrand() { return cardBrand; }
    public void setCardBrand(String cardBrand) { this.cardBrand = cardBrand; }

    @DynamoDbAttribute("expiryMonth")
    public int getExpiryMonth() { return expiryMonth; }
    public void setExpiryMonth(int expiryMonth) { this.expiryMonth = expiryMonth; }

    @DynamoDbAttribute("expiryYear")
    public int getExpiryYear() { return expiryYear; }
    public void setExpiryYear(int expiryYear) { this.expiryYear = expiryYear; }
}