package com.cdac.repository;

import com.cdac.entity.FarmerProfile;
import com.cdac.entity.User;
import com.cdac.entity.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FarmerProfileRepository extends JpaRepository<FarmerProfile, Long> {
    Optional<FarmerProfile> findByUser(User user);

    Optional<FarmerProfile> findByUserEmail(String email);

    boolean existsByUser(User user);

    List<FarmerProfile> findByVerificationStatus(VerificationStatus verificationStatus);
}
