
package com.cdac.cart.serviceImpl;

import org.springframework.stereotype.Service;
import com.cdac.entity.Product;
import com.cdac.common.enums.ProductStatus;

import com.cdac.cart.repository.CartRepository;
import com.cdac.cart.repository.CartItemRepository;
import com.cdac.repository.ProductRepository;
import com.cdac.user.repository.UserRepository;
import com.cdac.cart.service.CartService;
import com.cdac.cart.dto.AddToCartRequest;
import com.cdac.cart.dto.UpdateCartItemRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.cdac.cart.entity.Cart;
import com.cdac.cart.entity.CartItem;
import com.cdac.cart.dto.CartResponse;
import com.cdac.cart.dto.CartItemResponse;
import com.cdac.user.entity.User;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartServiceImpl(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    

@Override
@Transactional
public CartResponse addToCart(Long userId, AddToCartRequest request) {

    //  Find the user
    User user = userRepository.findById(userId)
            .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

    //  Find or create the user's cart
    Cart cart = cartRepository.findByUserId(userId)
            .orElseGet(() -> {
                Cart newCart = new Cart();
                newCart.setUser(user);
                return cartRepository.save(newCart);
            });

    //  Find the product
    Product product = productRepository.findById(request.getProductId())
            .orElseThrow(() ->
                    new IllegalArgumentException("Product not found"));

    //  Check product availability
    if (product.getStatus() != ProductStatus.AVAILABLE) {
        throw new IllegalArgumentException("Product is not available");
    }

    //  Check whether the product already exists in the cart
    CartItem cartItem = cartItemRepository
            .findByCartIdAndProductId(cart.getId(), product.getId())
            .orElse(null);

    // Calculate the final quantity
    BigDecimal finalQuantity = request.getQuantity();

    if (cartItem != null) {
        finalQuantity = cartItem.getQuantity().add(request.getQuantity());
    }

    // Check sufficient stock
    if (product.getAvailableQuantity() == null ||
            product.getAvailableQuantity().compareTo(finalQuantity) < 0) {
        throw new IllegalArgumentException("Insufficient product stock");
    }

    //  Update existing item or create a new item
    if (cartItem != null) {

        cartItem.setQuantity(finalQuantity);

    } else {

        cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(finalQuantity);
    }

    // Save cart item
    cartItemRepository.save(cartItem);

    //  Return updated cart
    return getCart(userId);
}

@Override
@Transactional
public CartResponse getCart(Long userId) {

    // Find the user's cart
    Cart cart = cartRepository.findByUserId(userId)
            .orElseGet(() -> {

                // Find the user
                User user = userRepository.findById(userId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("User not found"));

                // Create an empty cart
                Cart newCart = new Cart();
                newCart.setUser(user);

                return cartRepository.save(newCart);
            });

    //  Retrieve all items in this cart
    List<CartItem> cartItems =
            cartItemRepository.findByCartId(cart.getId());

    //  Prepare response DTOs
    List<CartItemResponse> itemResponses = new ArrayList<>();

    BigDecimal totalAmount = BigDecimal.ZERO;

    for (CartItem item : cartItems) {

        BigDecimal subtotal = item.getProduct()
                .getPrice()
                .multiply(item.getQuantity());

        CartItemResponse itemResponse = new CartItemResponse();

        itemResponse.setCartItemId(item.getId());
        itemResponse.setProductId(item.getProduct().getId());
        itemResponse.setProductName(item.getProduct().getName());
        itemResponse.setPrice(item.getProduct().getPrice());
        itemResponse.setQuantity(item.getQuantity());
        itemResponse.setSubtotal(subtotal);

        itemResponses.add(itemResponse);

        totalAmount = totalAmount.add(subtotal);
    }

    //Prepare final cart response
    CartResponse response = new CartResponse();

    response.setCartId(cart.getId());
    response.setItems(itemResponses);
    response.setTotalItems(cartItems.size());
    response.setTotalAmount(totalAmount);

    return response;
 }





@Override
@Transactional
public CartResponse updateCartItem(
        Long userId, Long itemId, UpdateCartItemRequest request) {

    // Step 1: Find the user's cart
    Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Cart not found"));

    // Step 2: Find the cart item
    CartItem cartItem = cartItemRepository.findById(itemId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Cart item not found"));

    // Step 3: Verify that the item belongs to this user's cart
    if (!cartItem.getCart().getId().equals(cart.getId())) {
        throw new IllegalArgumentException(
                "This item does not belong to your cart");
    }

    // Step 4: Get the product
    Product product = cartItem.getProduct();

    // Step 5: Check product availability
    if (product.getStatus() != ProductStatus.AVAILABLE) {
        throw new IllegalArgumentException("Product is not available");
    }

    // Step 6: Check sufficient stock
    BigDecimal newQuantity = request.getQuantity();

    if (product.getAvailableQuantity() == null ||
            product.getAvailableQuantity().compareTo(newQuantity) < 0) {
        throw new IllegalArgumentException("Insufficient product stock");
    }

    // Step 7: Update the quantity
    cartItem.setQuantity(newQuantity);

    // Step 8: Save the updated item
    cartItemRepository.save(cartItem);

    // Step 9: Return updated cart
    return getCart(userId);
}


@Override
@Transactional
public void removeCartItem(Long userId, Long itemId) {

    //  Find the user's cart
    Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Cart not found"));

    //  Find the cart item
    CartItem cartItem = cartItemRepository.findById(itemId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Cart item not found"));

    //  Verify that the item belongs to this user's cart
    if (!cartItem.getCart().getId().equals(cart.getId())) {
        throw new IllegalArgumentException(
                "This item does not belong to your cart");
    }

    //  Delete the cart item
    cartItemRepository.delete(cartItem);
}

@Override
@Transactional
public void clearCart(Long userId) {

    //  Find the user's cart
    Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Cart not found"));

    //  Find all items in the cart
    List<CartItem> cartItems =
            cartItemRepository.findByCartId(cart.getId());

    //  Delete all cart items
    cartItemRepository.deleteAll(cartItems);
}



}
