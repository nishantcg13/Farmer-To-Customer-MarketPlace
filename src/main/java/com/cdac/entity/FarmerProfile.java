package com.cdac.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "farmer_profile")
public class FarmerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @OneToOne(fetch = FetchType.LAZY , optional = false)
    @JoinColumn(name = "user_id", nullable = false , unique = true , foreignKey = @ForeignKey(name = "fk_farmer_user"))
    private User user;

    @Column(name = "farmer_name" , nullable = false)
    @NotBlank(message = "Farmer name cannot be blank")
    private String farmerName;

    @Column(name = "village_name" , nullable = false )
    @NotBlank(message =  "Village cannot be blank")
    private String village;

    @Column(name = "district_name" , nullable = false)
    @NotBlank(message = "district cannot be blank")
    private String district;

    @Column(name ="state_name" , nullable = false)
    @NotBlank(message = "state cannot be blank")
    private String state;

    @Column(name = "pincode" , nullable = false)
    @NotBlank(message = "state cannot be blank")
    private String pincode;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false , name = "verification_status")
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

}
