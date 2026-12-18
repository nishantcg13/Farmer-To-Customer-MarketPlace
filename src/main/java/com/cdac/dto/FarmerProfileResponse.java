package com.cdac.dto;

import com.cdac.entity.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FarmerProfileResponse {
    private Long id;
    private Long userId;
    private String farmerName;
    private String village;
    private String district;
    private String state;
    private String pincode;
    private VerificationStatus verificationStatus;
}
