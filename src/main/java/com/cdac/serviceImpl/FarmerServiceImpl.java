package com.cdac.serviceImpl;

import com.cdac.dto.*;
import com.cdac.entity.FarmerDocument;
import com.cdac.entity.FarmerProfile;
import com.cdac.entity.User;
import com.cdac.entity.VerificationStatus;
import com.cdac.repository.FarmerDocumentRepository;
import com.cdac.repository.FarmerProfileRepository;
import com.cdac.repository.UserRepository;
import com.cdac.service.FarmerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FarmerServiceImpl implements FarmerService {

    private final FarmerProfileRepository farmerProfileRepository;
    private final FarmerDocumentRepository farmerDocumentRepository;
    private final UserRepository userRepository;

    public FarmerServiceImpl(
            FarmerProfileRepository farmerProfileRepository,
            FarmerDocumentRepository farmerDocumentRepository,
            UserRepository userRepository) {
        this.farmerProfileRepository = farmerProfileRepository;
        this.farmerDocumentRepository = farmerDocumentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public FarmerProfileResponse createFarmerProfile(String email, FarmerProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        if (farmerProfileRepository.existsByUser(user)) {
            throw new RuntimeException("Farmer profile already exists for this user");
        }

        FarmerProfile profile = new FarmerProfile();
        profile.setUser(user);
        applyProfileFields(profile, request);
        profile.setVerificationStatus(VerificationStatus.PENDING);

        return mapToProfileResponse(farmerProfileRepository.save(profile));
    }

    @Override
    public FarmerProfileResponse getOwnFarmerProfile(String email) {
        return mapToProfileResponse(findProfileByEmail(email));
    }

    @Override
    public FarmerProfileResponse updateFarmerProfile(String email, FarmerProfileRequest request) {
        FarmerProfile profile = findProfileByEmail(email);
        applyProfileFields(profile, request);
        return mapToProfileResponse(farmerProfileRepository.save(profile));
    }

    @Override
    public FarmerDocumentResponse uploadVerificationDocument(String email, FarmerDocumentRequest request) {
        FarmerProfile profile = findProfileByEmail(email);

        FarmerDocument document = new FarmerDocument();
        document.setFarmer(profile);
        document.setDocumentType(request.getDocumentType());
        document.setDocumentUrl(request.getDocumentUrl());
        document.setVerificationStatus(VerificationStatus.PENDING);

        return mapToDocumentResponse(farmerDocumentRepository.save(document));
    }

    @Override
    public VerificationStatusResponse getVerificationStatus(String email) {
        FarmerProfile profile = findProfileByEmail(email);
        List<FarmerDocumentResponse> documents = farmerDocumentRepository.findByFarmer(profile)
                .stream()
                .map(this::mapToDocumentResponse)
                .toList();

        return new VerificationStatusResponse(
                profile.getId(),
                profile.getVerificationStatus(),
                documents
        );
    }

    @Override
    public List<FarmerProfileResponse> getPendingFarmers() {
        return farmerProfileRepository.findByVerificationStatus(VerificationStatus.PENDING)
                .stream()
                .map(this::mapToProfileResponse)
                .toList();
    }

    @Override
    @Transactional
    public FarmerProfileResponse verifyFarmer(Long farmerId, VerifyFarmerRequest request) {
        if (request.getStatus() != VerificationStatus.APPROVED
                && request.getStatus() != VerificationStatus.REJECTED) {
            throw new RuntimeException("Verification status must be APPROVED or REJECTED");
        }

        FarmerProfile profile = farmerProfileRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer profile not found with id: " + farmerId));

        profile.setVerificationStatus(request.getStatus());
        FarmerProfile savedProfile = farmerProfileRepository.save(profile);

        List<FarmerDocument> documents = farmerDocumentRepository.findByFarmer(savedProfile);
        for (FarmerDocument document : documents) {
            if (document.getVerificationStatus() == VerificationStatus.PENDING) {
                document.setVerificationStatus(request.getStatus());
            }
        }
        farmerDocumentRepository.saveAll(documents);

        return mapToProfileResponse(savedProfile);
    }

    private FarmerProfile findProfileByEmail(String email) {
        return farmerProfileRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Farmer profile not found for user: " + email));
    }

    private void applyProfileFields(FarmerProfile profile, FarmerProfileRequest request) {
        profile.setFarmerName(request.getFarmerName());
        profile.setVillage(request.getVillage());
        profile.setDistrict(request.getDistrict());
        profile.setState(request.getState());
        profile.setPincode(request.getPincode());
    }

    private FarmerProfileResponse mapToProfileResponse(FarmerProfile profile) {
        return new FarmerProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getFarmerName(),
                profile.getVillage(),
                profile.getDistrict(),
                profile.getState(),
                profile.getPincode(),
                profile.getVerificationStatus()
        );
    }

    private FarmerDocumentResponse mapToDocumentResponse(FarmerDocument document) {
        return new FarmerDocumentResponse(
                document.getId(),
                document.getFarmer().getId(),
                document.getDocumentType(),
                document.getDocumentUrl(),
                document.getVerificationStatus(),
                document.getUploadedAt()
        );
    }
}
