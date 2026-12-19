package com.cdac.dto;

import com.cdac.entity.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerificationStatusResponse {
    private Long farmerId;
    private VerificationStatus verificationStatus;
    private List<FarmerDocumentResponse> documents;
}
