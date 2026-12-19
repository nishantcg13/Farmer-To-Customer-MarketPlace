
package com.cdac.wishlist.serviceimpl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import com.cdac.wishlist.dto.WishlistItemResponse;
import com.cdac.wishlist.dto.WishlistResponse;
import com.cdac.wishlist.service.WishlistService;
import com.cdac.wishlist.repository.WishlistRepository;
import com.cdac.wishlist.repository.WishlistItemRepository;
import com.cdac.wishlist.entity.Wishlist;
import com.cdac.wishlist.entity.WishlistItem;

import com.cdac.user.entity.User;
import com.cdac.user.repository.UserRepository;

import com.cdac.entity.Product;
import com.cdac.repository.ProductRepository;

@Service
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public WishlistServiceImpl(
            WishlistRepository wishlistRepository,
            WishlistItemRepository wishlistItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository) {

        this.wishlistRepository = wishlistRepository;
        this.wishlistItemRepository = wishlistItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    // Add product to wishlist
    @Override
    @Transactional
    public void addToWishlist(Long userId, Long productId) {

        // 1. Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // 2. Find product
        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));

        // 3. Find or create wishlist
        Wishlist wishlist = wishlistRepository.findByUser_Id(userId)
                .orElseGet(() -> {
                    Wishlist newWishlist = new Wishlist();
                    newWishlist.setUser(user);
                    return wishlistRepository.save(newWishlist);
                });

        // 4. Check for duplicate product
        boolean alreadyExists =
                wishlistItemRepository.existsByWishlist_IdAndProduct_Id(
                        wishlist.getId(), productId);

        if (alreadyExists) {
            return;
        }

        // 5. Create and save wishlist item
        WishlistItem item = new WishlistItem();
        item.setWishlist(wishlist);
        item.setProduct(product);

        wishlistItemRepository.save(item);
    }

    // Get complete wishlist
    @Override
    @Transactional(readOnly = true)
    public WishlistResponse getWishlist(Long userId) {

        // 1. Find user's wishlist
        Wishlist wishlist = wishlistRepository.findByUser_Id(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Wishlist not found"));

        // 2. Fetch wishlist items
        List<WishlistItem> wishlistItems =
                wishlistItemRepository.findByWishlist_Id(wishlist.getId());

        // 3. Convert entities into DTOs
        List<WishlistItemResponse> items = wishlistItems.stream()
                .map(item -> {
                    WishlistItemResponse response = new WishlistItemResponse();

                    response.setWishlistItemId(item.getId());
                    response.setProductId(item.getProduct().getId());
                    response.setProductName(item.getProduct().getName());
                    response.setPrice(item.getProduct().getPrice());
                    response.setAddedAt(item.getAddedAt());

                    return response;
                })
                .collect(Collectors.toList());

        // 4. Prepare final response
        WishlistResponse response = new WishlistResponse();

        response.setWishlistId(wishlist.getId());
        response.setItems(items);
        response.setTotalItems(items.size());

        return response;
    }
}
