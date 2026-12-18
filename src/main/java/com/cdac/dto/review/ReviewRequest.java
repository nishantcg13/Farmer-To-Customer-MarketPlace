
package com.cdac.dto.review;

import jakarta.validation.constraints.*;

public record ReviewRequest(

    @NotNull(message = "Order ID is required")
    @Positive
    Long orderId,

    @NotNull(message = "Order item ID is required")
    @Positive
    Long orderItemId,

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Minimum rating is 1")
    @Max(value = 5, message = "Maximum rating is 5")
    Integer rating,

    @Size(max = 1000)
    String comment

) {
}
