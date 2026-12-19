package com.cdac.service;

import com.cdac.dto.*;

import java.util.List;

public interface FarmerService {
    FarmerProfileResponse createFarmerProfile(String email, FarmerProfileRequest request);

    FarmerProfileResponse getOwnFarmerProfile(String email);

    FarmerProfileResponse updateFarmerProfile(String email, FarmerProfileRequest request);

    FarmerDocumentResponse uploadVerificationDocument(String email, FarmerDocumentRequest request);

    VerificationStatusResponse getVerificationStatus(String email);

    List<FarmerProfileResponse> getPendingFarmers();

    FarmerProfileResponse verifyFarmer(Long farmerId, VerifyFarmerRequest request);
}
