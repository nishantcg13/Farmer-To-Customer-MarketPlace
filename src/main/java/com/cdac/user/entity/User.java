package com.cdac.user.entity;

import com.cdac.common.enums.UserRole;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import java.time.LocalDateTime;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
@Entity
@Table(name = "users")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotBlank(message = "Name is required")
	@Size(max = 100, message = "Name cannot exceed 100 characters" )
	@Column(length = 100)
	private String name;
	
	@NotBlank(message = "Email is required")
	@Email(message = "Please enter a valid email address")
	@Column(length = 150, nullable = false, unique = true)
	private String email;
	
	 @Column(nullable = false, length = 255)
	 private String password;
	
	 @Column(length = 15)
	 private String mobileNumber;
	 
	 @Enumerated(EnumType.STRING)
	 @Column(nullable = false)
	 private UserRole role;
	 
	 public Long getId() {
		return id;
	}

	 public void setId(Long id) {
		 this.id = id;
	 }

	 public String getName() {
		 return name;
	 }

	 public void setName(String name) {
		 this.name = name;
	 }

	 public String getEmail() {
		 return email;
	 }

	 public void setEmail(String email) {
		 this.email = email;
	 }

	 public String getPassword() {
		 return password;
	 }

	 public void setPassword(String password) {
		 this.password = password;
	 }

	 public String getMobileNumber() {
		 return mobileNumber;
	 }

	 public void setMobileNumber(String mobileNumber) {
		 this.mobileNumber = mobileNumber;
	 }

	 public UserRole getRole() {
		 return role;
	 }

	 public void setRole(UserRole role) {
		 this.role = role;
	 }

	 public Boolean getEnabled() {
		 return enabled;
	 }

	 public void setEnabled(Boolean enabled) {
		 this.enabled = enabled;
	 }

	 public LocalDateTime getCreatedAt() {
		 return createdAt;
	 }

	 public void setCreatedAt(LocalDateTime createdAt) {
		 this.createdAt = createdAt;
	 }

	 public LocalDateTime getUpdatedAt() {
		 return updatedAt;
	 }

	 public void setUpdatedAt(LocalDateTime updatedAt) {
		 this.updatedAt = updatedAt;
	 }

	 @Column(nullable = false)
	 private Boolean enabled = true;
	 private LocalDateTime createdAt;
	 private LocalDateTime updatedAt;
	 
	 @PrePersist
	 protected void onCreate() {
		 createdAt = LocalDateTime.now();
		 updatedAt = LocalDateTime.now();
	 }
	 
	 @PreUpdate
	 protected void onUpdate() {
		 updatedAt = LocalDateTime.now();
	 }
	 
	

}
