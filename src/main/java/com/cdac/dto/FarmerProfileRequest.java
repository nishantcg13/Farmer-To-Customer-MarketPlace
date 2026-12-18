package com.cdac.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FarmerProfileRequest {

    @NotBlank(message = "Farmer name cannot be blank")
    private String farmerName;

    @NotBlank(message = "Village cannot be blank")
    private String village;

    @NotBlank(message = "District cannot be blank")
    private String district;

    @NotBlank(message = "State cannot be blank")
    private String state;

    @NotBlank(message = "Pincode cannot be blank")
    private String pincode;
}
