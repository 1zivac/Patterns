package com.ordermanagement.patterns.behavioral.chain;

// PATTERN 14: Chain of Responsibility - Payment validation handler
public class PaymentValidator extends OrderValidator {

    private static final java.util.Set<String> VALID_TYPES =
            java.util.Set.of("STRIPE", "PAYPAL", "CASH");

    @Override
    public void validate(OrderValidationRequest request) {
        String paymentType = request.getPaymentType();
        if (paymentType == null || !VALID_TYPES.contains(paymentType.toUpperCase())) {
            throw new ValidationException(
                    "Invalid payment type: " + paymentType + ". Must be one of: STRIPE, PAYPAL, CASH");
        }
        handleNext(request);
    }
}
