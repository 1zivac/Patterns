package com.ordermanagement.patterns.behavioral.chain;

// PATTERN 14: Chain of Responsibility - Address validation handler
public class AddressValidator extends OrderValidator {

    @Override
    public void validate(OrderValidationRequest request) {
        String deliveryType = request.getOrder() != null
                ? request.getOrder().getDeliveryType()
                : null;

        if (!"PICKUP".equalsIgnoreCase(deliveryType)) {
            String address = request.getOrder() != null
                    ? request.getOrder().getDeliveryAddress()
                    : null;
            if (address == null || address.isBlank()) {
                throw new ValidationException(
                        "Delivery address is required for delivery type: " + deliveryType);
            }
        }
        handleNext(request);
    }
}
