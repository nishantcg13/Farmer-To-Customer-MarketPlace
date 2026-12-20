package com.cdac.wishlist.entity;

import com.cdac.entity.Product;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import java.time.LocalDateTime;
import jakarta.persistence.PrePersist;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "wishlist_items",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"wishlist_id", "product_id"})
    }
)
public class WishlistItem {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne
	@JoinColumn(name = "wishlist_id", nullable = false)
	private Wishlist wishlist;
	
	@ManyToOne
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;
	
	private LocalDateTime addedAt;
	
	@PrePersist
	protected void onCreate() {
	    addedAt = LocalDateTime.now();
	}
	public Long getId() {
	    return id;
	}

	public Wishlist getWishlist() {
	    return wishlist;
	}

	public void setWishlist(Wishlist wishlist) {
	    this.wishlist = wishlist;
	}

	public Product getProduct() {
	    return product;
	}

	public void setProduct(Product product) {
	    this.product = product;
	}

	public LocalDateTime getAddedAt() {
	    return addedAt;
	}

}
