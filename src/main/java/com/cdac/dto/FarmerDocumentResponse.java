package com.cdac.dto;

import com.cdac.entity.DocumentType;
import com.cdac.entity.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FarmerDocumentResponse {
    private Long id;
    private Long farmerId;
    private DocumentType documentType;
    private String documentUrl;
    private VerificationStatus verificationStatus;
    private LocalDateTime uploadedAt;
}
