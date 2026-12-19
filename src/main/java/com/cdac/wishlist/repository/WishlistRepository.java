package com.cdac.wishlist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.cdac.wishlist.entity.Wishlist;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    Optional<Wishlist> findByUser_Id(Long userId);

}