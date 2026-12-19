
package com.cdac.cart.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;

import com.cdac.cart.service.CartService;
import com.cdac.cart.dto.AddToCartRequest;
import com.cdac.cart.dto.UpdateCartItemRequest;
import com.cdac.cart.dto.CartResponse;

@RestController
@RequestMapping("/api/v1/cart")
@Validated
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Get user's cart
    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @RequestParam Long userId) {

        return ResponseEntity.ok(cartService.getCart(userId));
    }

    // Add product to cart
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addToCart(
            @RequestParam Long userId,
            @Valid @RequestBody AddToCartRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.addToCart(userId, request));
    }

    // Update cart item quantity
    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateCartItem(
            @RequestParam Long userId,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        return ResponseEntity.ok(
                cartService.updateCartItem(userId, itemId, request));
    }

    // Remove a cart item
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> removeCartItem(
            @RequestParam Long userId,
            @PathVariable Long itemId) {

        cartService.removeCartItem(userId, itemId);
        return ResponseEntity.noContent().build();
    }

    // Clear entire cart
    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(
            @RequestParam Long userId) {

        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }
}
