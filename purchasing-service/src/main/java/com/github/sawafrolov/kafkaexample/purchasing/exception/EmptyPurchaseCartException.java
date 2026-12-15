package com.github.sawafrolov.kafkaexample.purchasing.exception;

public class EmptyPurchaseCartException extends RuntimeException {

    public EmptyPurchaseCartException() {
        super("The purchase cart is empty!");
    }
}
