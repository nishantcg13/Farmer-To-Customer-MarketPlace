package com.cdac.service;

import java.util.List;

import com.cdac.dto.review.ReviewRequest;
import com.cdac.dto.review.ReviewResponse;
import com.cdac.dto.review.ReviewUpdateRequest;

public interface ReviewService {

    ReviewResponse addReview(
            Long consumerId, ReviewRequest request);

    ReviewResponse updateReview(
            Long consumerId,
            Long reviewId,
            ReviewUpdateRequest request);

    void deleteReview(
            Long consumerId, Long reviewId);

    List<ReviewResponse> getProductReviews(
            Long productId);

    List<ReviewResponse> getFarmerReviews(
            Long farmerId);

    List<ReviewResponse> getMyReviews(
            Long consumerId);

    Double getAverageRating(Long productId);

    long getReviewCount(Long productId);
}