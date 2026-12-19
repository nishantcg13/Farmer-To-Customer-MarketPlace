package com.cdac.serviceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cdac.dto.review.ReviewRequest;
import com.cdac.dto.review.ReviewResponse;
import com.cdac.dto.review.ReviewUpdateRequest;
import com.cdac.entity.Review;
import com.cdac.order.entity.Order;
import com.cdac.order.entity.Order.OrderStatus;
import com.cdac.order.entity.OrderItem;
import com.cdac.repository.ReviewRepository;
import com.cdac.service.ReviewService;

import jakarta.persistence.EntityManager;

@Service
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final EntityManager entityManager;

    public ReviewServiceImpl(
            ReviewRepository reviewRepository,
            EntityManager entityManager) {

        this.reviewRepository = reviewRepository;
        this.entityManager = entityManager;
    }

    // Add review
    @Override
    public ReviewResponse addReview(
            Long consumerId, ReviewRequest request) {

        OrderItem orderItem = entityManager.find(
                OrderItem.class, request.orderItemId());

        if (orderItem == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order item not found");
        }

        Order order = orderItem.getOrder();

        if (consumerId == null ||
                !Objects.equals(order.getConsumerId(), consumerId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only review your own purchases");
        }

        if (!Objects.equals(order.getId(), request.orderId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order item does not belong to this order");
        }

        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only delivered orders can be reviewed");
        }

        if (reviewRepository.existsByOrderItem_Id(orderItem.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Review already exists for this order item");
        }

        validateRating(request.rating());

        Review review = new Review();

        review.setOrderItem(orderItem);
        review.setConsumerId(consumerId);
        review.setProductId(orderItem.getProductId());
        review.setFarmerId(orderItem.getFarmerId());
        review.setRating(request.rating());
        review.setComment(request.comment());

        Review savedReview = reviewRepository.saveAndFlush(review);

        return toResponse(savedReview);
    }

    // Update review
    @Override
    public ReviewResponse updateReview(
            Long consumerId,
            Long reviewId,
            ReviewUpdateRequest request) {

        Review review = findReview(reviewId);

        validateOwner(review, consumerId);
        validateRating(request.rating());

        review.setRating(request.rating());
        review.setComment(request.comment());

        Review updatedReview = reviewRepository.saveAndFlush(review);

        return toResponse(updatedReview);
    }

    // Delete review
    @Override
    public void deleteReview(Long consumerId, Long reviewId) {

        Review review = findReview(reviewId);

        validateOwner(review, consumerId);

        reviewRepository.delete(review);
    }

    // Get product reviews
    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getProductReviews(Long productId) {

        List<Review> reviews =
                reviewRepository.findByProductId(productId);

        return toResponseList(reviews);
    }

    // Get farmer reviews
    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getFarmerReviews(Long farmerId) {

        List<Review> reviews =
                reviewRepository.findByFarmerId(farmerId);

        return toResponseList(reviews);
    }

    // Get customer's own reviews
    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getMyReviews(Long consumerId) {

        List<Review> reviews =
                reviewRepository.findByConsumerId(consumerId);

        return toResponseList(reviews);
    }

    // Get average product rating
    @Override
    @Transactional(readOnly = true)
    public Double getAverageRating(Long productId) {

        Double average =
                reviewRepository.findAverageRatingByProductId(productId);

        if (average == null) {
            return 0.0;
        }

        return average;
    }

    // Count product reviews
    @Override
    @Transactional(readOnly = true)
    public long getReviewCount(Long productId) {

        return reviewRepository.countByProductId(productId);
    }

    // Find review by ID
    private Review findReview(Long reviewId) {

        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Review not found"));
    }

    // Validate review ownership
    private void validateOwner(Review review, Long consumerId) {

        if (consumerId == null ||
                !Objects.equals(review.getConsumerId(), consumerId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot modify another customer's review");
        }
    }

    // Validate rating
    private void validateRating(Integer rating) {

        if (rating == null || rating < 1 || rating > 5) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rating must be between 1 and 5");
        }
    }

    // Convert entity into response DTO
    private ReviewResponse toResponse(Review review) {

        return new ReviewResponse(
                review.getId(),
                review.getOrderItem().getId(),
                review.getConsumerId(),
                review.getProductId(),
                review.getFarmerId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }

    // Convert entity list into response DTO list
    private List<ReviewResponse> toResponseList(List<Review> reviews) {

        List<ReviewResponse> responses = new ArrayList<>();

        for (Review review : reviews) {
            responses.add(toResponse(review));
        }

        return responses;
    }
}