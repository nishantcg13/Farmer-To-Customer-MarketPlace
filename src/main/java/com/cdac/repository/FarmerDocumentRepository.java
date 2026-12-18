package com.cdac.repository;

import com.cdac.entity.FarmerDocument;
import com.cdac.entity.FarmerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FarmerDocumentRepository extends JpaRepository<FarmerDocument, Long> {
    List<FarmerDocument> findByFarmer(FarmerProfile farmer);
}
