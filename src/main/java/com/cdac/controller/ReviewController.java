package com.cdac.controller;

import com.cdac.dto.review.ReviewRequest;
import com.cdac.dto.review.ReviewResponse;
import com.cdac.dto.review.ReviewUpdateRequest;
import com.cdac.entity.Product;
import com.cdac.entity.User;
import com.cdac.repository.ProductRepository;
import com.cdac.repository.ReviewRepository;
import com.cdac.repository.UserRepository;
import com.cdac.service.ReviewService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ReviewController(
            ReviewService reviewService,
            ReviewRepository reviewRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {
        this.reviewService = reviewService;
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // ==================== THYMELEAF PRODUCT REVIEWS PAGE ====================

    @GetMapping("/reviews/product/{id}")
    public String productReviewsPage(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id).orElseThrow();
        List<Map<String, Object>> list = reviewRepository.findByProductId(id).stream()
                .map(r -> {
                    String name = userRepository.findById(r.getConsumerId()).map(User::getName).orElse("Customer");
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", r.getId());
                    m.put("customerName", name);
                    m.put("rating", r.getRating());
                    m.put("comment", r.getComment());
                    m.put("createdAt", r.getCreatedAt());
                    return m;
                })
                .toList();

        model.addAttribute("product", Map.of("id", product.getId(), "name", product.getName()));
        model.addAttribute("reviews", list);
        model.addAttribute("reviewRequest", Map.of("rating", 5, "comment", ""));
        return "reviews/product-reviews";
    }

    @PostMapping("/reviews/product/{id}/add")
    public String addReviewPage(@PathVariable Long id,
                                @RequestParam int rating,
                                @RequestParam String comment,
                                HttpSession session,
                                RedirectAttributes ra) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        ra.addFlashAttribute("errorMessage",
                "Reviews can be submitted for delivered order items via /api/reviews.");
        return "redirect:/reviews/product/" + id;
    }
}
