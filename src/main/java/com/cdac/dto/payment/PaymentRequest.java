
package com.cdac.dto.payment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(

    @NotNull(message = "Order ID is required")
    @Positive(message = "Invalid order ID")
    Long orderId

) {
}
