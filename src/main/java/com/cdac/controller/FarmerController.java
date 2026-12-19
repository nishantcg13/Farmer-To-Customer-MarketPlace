package com.cdac.controller;

import com.cdac.dto.FarmerDocumentRequest;
import com.cdac.dto.FarmerDocumentResponse;
import com.cdac.dto.FarmerProfileRequest;
import com.cdac.dto.FarmerProfileResponse;
import com.cdac.dto.VerificationStatusResponse;
import com.cdac.service.FarmerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/farmers")
@PreAuthorize("hasRole('FARMER')")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @PostMapping("/profile")
    public ResponseEntity<FarmerProfileResponse> createFarmerProfile(
            Authentication authentication,
            @Valid @RequestBody FarmerProfileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(farmerService.createFarmerProfile(authentication.getName(), request));
    }

    @GetMapping("/profile/me")
    public ResponseEntity<FarmerProfileResponse> getOwnFarmerProfile(Authentication authentication) {
        return ResponseEntity.ok(farmerService.getOwnFarmerProfile(authentication.getName()));
    }

    @PutMapping("/profile/me")
    public ResponseEntity<FarmerProfileResponse> updateFarmerProfile(
            Authentication authentication,
            @Valid @RequestBody FarmerProfileRequest request) {
        return ResponseEntity.ok(farmerService.updateFarmerProfile(authentication.getName(), request));
    }

    @PostMapping("/verification-documents")
    public ResponseEntity<FarmerDocumentResponse> uploadVerificationDocument(
            Authentication authentication,
            @Valid @RequestBody FarmerDocumentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(farmerService.uploadVerificationDocument(authentication.getName(), request));
    }

    @GetMapping("/verification-status")
    public ResponseEntity<VerificationStatusResponse> getVerificationStatus(Authentication authentication) {
        return ResponseEntity.ok(farmerService.getVerificationStatus(authentication.getName()));
    }
}
