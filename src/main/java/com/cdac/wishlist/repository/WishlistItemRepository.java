package com.cdac.wishlist.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.cdac.wishlist.entity.WishlistItem;
import java.util.List;
import java.util.Optional;


public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
	
	List<WishlistItem> findByWishlist_Id(Long wishlistId);
	boolean existsByWishlist_IdAndProduct_Id(Long wishlistId, Long productId);
	
	Optional<WishlistItem> findByWishlist_IdAndProduct_Id(
	        Long wishlistId, Long productId);

}
