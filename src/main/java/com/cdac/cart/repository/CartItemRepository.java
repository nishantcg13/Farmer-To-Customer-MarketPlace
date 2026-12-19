package com.cdac.cart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.cdac.cart.entity.CartItem;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
	List<CartItem> findByCartId(Long cartId);
	
	Optional<CartItem> findByCartIdAndProductId(
	        Long cartId, Long productId);
	
	boolean existsByCartIdAndProductId(Long cartId, Long productId);
	

}
