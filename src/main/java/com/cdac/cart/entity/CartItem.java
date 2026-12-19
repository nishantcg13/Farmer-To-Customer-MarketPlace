package com.cdac.cart.entity;

import com.cdac.entity.Product;
import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Column;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.FetchType;
@Entity
@Table(
		name = "cart_items",
		uniqueConstraints = {
				@UniqueConstraint(columnNames = {"cart_id","product_id"})
		}
	)	
public class CartItem {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cart_id", nullable = false)
	private Cart cart;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal quantity;
	
	public Long getId() {
	    return id;
	}

	public Cart getCart() {
	    return cart;
	}

	public void setCart(Cart cart) {
	    this.cart = cart;
	}

	public Product getProduct() {
	    return product;
	}

	public void setProduct(Product product) {
	    this.product = product;
	}

	public BigDecimal getQuantity() {
	    return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
	    this.quantity = quantity;
	}

}
