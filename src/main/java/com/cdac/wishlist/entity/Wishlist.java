package com.cdac.wishlist.entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import com.cdac.user.entity.User;
import java.time.LocalDateTime;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Entity
@Table(name = "wishlist")
public class Wishlist {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@OneToOne
	@JoinColumn(name = "user_id", nullable = false, unique = true)
	private User user;
	
	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;
	
	@PrePersist
	protected void onCreate() {
	    LocalDateTime now = LocalDateTime.now();
	    createdAt = now;
	    updatedAt = now;
	}

	@PreUpdate
	protected void onUpdate() {
	    updatedAt = LocalDateTime.now();
	}
	public Long getId() {
	    return id;
	}

	public User getUser() {
	    return user;
	}

	public void setUser(User user) {
	    this.user = user;
	}

	public LocalDateTime getCreatedAt() {
	    return createdAt;
	}

	public LocalDateTime getUpdatedAt() {
	    return updatedAt;
	}

}
