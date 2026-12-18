package com.cdac.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "address")
@Getter
@Setter

public class UserAddress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Foreign Key to User
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_address_user")
    )
    private User user;

    @NotBlank(message = "Address is required")
    @Size(max = 255)
    @Column(length = 255, nullable = false)
    private String addressLine;

    @NotBlank
    @Size(max = 100)
    @Column(length = 100, nullable = false)
    private String city;

    @NotBlank
    @Size(max = 100)
    @Column(length = 100, nullable = false)
    private String district;

    @NotBlank
    @Size(max = 100)
    @Column(length = 100, nullable = false)
    private String state;

    @NotBlank
    @Pattern(regexp = "^[0-9]{6}$",
            message = "Invalid pincode")
    @Column(length = 10, nullable = false)
    private String pincode;

    @Size(max = 150)
    @Column(length = 150)
    private String landmark;

    @Column(nullable = false)
    private boolean isDefault = false;

}
