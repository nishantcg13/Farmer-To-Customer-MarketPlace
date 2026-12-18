package com.cdac.controller;

import com.cdac.dto.FarmerProfileResponse;
import com.cdac.dto.VerifyFarmerRequest;
import com.cdac.service.FarmerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/farmers")
@PreAuthorize("hasRole('ADMIN')")
public class AdminFarmerController {

    private final FarmerService farmerService;

    public AdminFarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @GetMapping("/pending")
    public ResponseEntity<List<FarmerProfileResponse>> getPendingFarmers() {
        return ResponseEntity.ok(farmerService.getPendingFarmers());
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<FarmerProfileResponse> verifyFarmer(
            @PathVariable Long id,
            @Valid @RequestBody VerifyFarmerRequest request) {
        return ResponseEntity.ok(farmerService.verifyFarmer(id, request));
    }
}
