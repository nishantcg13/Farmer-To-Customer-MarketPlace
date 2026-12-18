package com.cdac.dto;

import com.cdac.entity.VerificationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyFarmerRequest {

    @NotNull(message = "Verification status is required")
    private VerificationStatus status;
}
