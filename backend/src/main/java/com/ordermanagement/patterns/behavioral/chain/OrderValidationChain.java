package com.ordermanagement.patterns.behavioral.chain;

// PATTERN 14: Chain of Responsibility - builds the validation chain
public class OrderValidationChain {

    private OrderValidationChain() {}

    public static OrderValidator buildChain() {
        OrderValidator stockValidator   = new StockValidator();
        OrderValidator paymentValidator = new PaymentValidator();
        OrderValidator addressValidator = new AddressValidator();

        stockValidator.setNext(paymentValidator).setNext(addressValidator);
        return stockValidator;
    }
}
