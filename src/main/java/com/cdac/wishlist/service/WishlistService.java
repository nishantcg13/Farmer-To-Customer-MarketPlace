package com.cdac.wishlist.service;
import java.util.Optional;
import com.cdac.wishlist.dto.WishlistResponse;
import com.cdac.wishlist.entity.Wishlist;
import com.cdac.wishlist.repository.WishlistRepository;


public interface WishlistService {

    void addToWishlist(Long userId, Long productId);
    
    WishlistResponse getWishlist(Long userId);


	
}


