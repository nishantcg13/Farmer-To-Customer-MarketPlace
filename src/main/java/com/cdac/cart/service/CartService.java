package com.cdac.cart.service;

import com.cdac.cart.dto.AddToCartRequest;
import com.cdac.cart.dto.UpdateCartItemRequest;
import com.cdac.cart.dto.CartResponse;

public interface CartService {

    CartResponse getCart(Long userId);

    CartResponse addToCart(Long userId, AddToCartRequest request);

    CartResponse updateCartItem(
            Long userId,
            Long itemId,
            UpdateCartItemRequest request
    );

    void removeCartItem(Long userId, Long itemId);

    void clearCart(Long userId);

}