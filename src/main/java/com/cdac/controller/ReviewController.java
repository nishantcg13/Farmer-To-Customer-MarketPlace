package com.cdac.controller;

import java.util.List;
import java.util.Map;
import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.cdac.dto.review.ReviewRequest;
import com.cdac.dto.review.ReviewResponse;
import com.cdac.dto.review.ReviewUpdateRequest;
import com.cdac.service.ReviewService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Add review
    @PostMapping
    public ResponseEntity<ReviewResponse> addReview(
            Principal principal,
            @Valid @RequestBody ReviewRequest request) {

        Long consumerId = getConsumerId(principal);

        ReviewResponse response =
                reviewService.addReview(consumerId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Update review
    @PutMapping("/{reviewId}")
    public ResponseEntity<ReviewResponse> updateReview(
            Principal principal,
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewUpdateRequest request) {

        Long consumerId = getConsumerId(principal);

        ReviewResponse response =
                reviewService.updateReview(
                        consumerId, reviewId, request);

        return ResponseEntity.ok(response);
    }

    // Delete review
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            Principal principal,
            @PathVariable Long reviewId) {

        Long consumerId = getConsumerId(principal);

        reviewService.deleteReview(consumerId, reviewId);

        return ResponseEntity.noContent().build();
    }

    // Get customer's own reviews
    @GetMapping("/my")
    public ResponseEntity<List<ReviewResponse>> getMyReviews(
            Principal principal) {

        Long consumerId = getConsumerId(principal);

        return ResponseEntity.ok(
                reviewService.getMyReviews(consumerId));
    }

    // Get product reviews
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ReviewResponse>> getProductReviews(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                reviewService.getProductReviews(productId));
    }

    // Get farmer reviews
    @GetMapping("/farmer/{farmerId}")
    public ResponseEntity<List<ReviewResponse>> getFarmerReviews(
            @PathVariable Long farmerId) {

        return ResponseEntity.ok(
                reviewService.getFarmerReviews(farmerId));
    }

    // Get average rating and review count
    @GetMapping("/product/{productId}/rating")
    public ResponseEntity<Map<String, Object>> getRating(
            @PathVariable Long productId) {

        Double averageRating =
                reviewService.getAverageRating(productId);

        long reviewCount =
                reviewService.getReviewCount(productId);

        return ResponseEntity.ok(Map.of(
                "productId", productId,
                "averageRating", averageRating,
                "reviewCount", reviewCount
        ));
    }

    // Extract authenticated consumer ID
    private Long getConsumerId(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        try {
            return Long.valueOf(principal.getName());

        } catch (NumberFormatException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Unable to resolve authenticated user ID");
        }
    }
}