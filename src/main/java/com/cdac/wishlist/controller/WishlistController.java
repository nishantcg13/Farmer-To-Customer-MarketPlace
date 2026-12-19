package com.cdac.wishlist.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cdac.wishlist.service.WishlistService;
import com.cdac.wishlist.dto.WishlistResponse;

@RestController
@RequestMapping("/api/v1/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }
    
    @GetMapping
    public ResponseEntity<WishlistResponse> getWishlist(
            @RequestParam Long userId) {

        WishlistResponse response = wishlistService.getWishlist(userId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/items")
    public ResponseEntity<Void> addToWishlist(
            @RequestParam Long userId,
            @RequestParam Long productId) {

        wishlistService.addToWishlist(userId, productId);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}