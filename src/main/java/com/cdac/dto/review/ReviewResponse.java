
package com.cdac.dto.review;

import java.time.LocalDateTime;

public record ReviewResponse(
    Long id,
    Long orderItemId,
    Long consumerId,
    Long productId,
    Long farmerId,
    Integer rating,
    String comment,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
