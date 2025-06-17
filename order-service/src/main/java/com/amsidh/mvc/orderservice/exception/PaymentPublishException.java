package com.amsidh.mvc.orderservice.exception;

public class PaymentPublishException extends RuntimeException {
    public PaymentPublishException(String exceptionMessage, Exception e) {
        super(exceptionMessage, e);
    }
}
