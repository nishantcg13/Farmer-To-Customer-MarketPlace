package com.cdac.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "farmer_documents")
@Getter
@Setter
@NoArgsConstructor
public class FarmerDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Foreign Key to Farmer
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "farmer_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_document_farmer")
    )
    private FarmerProfile farmer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "document_type")
    private DocumentType documentType;

    @Column(length = 500, nullable = false, name = "document_url")
    private String documentUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "verification_status")
    private VerificationStatus verificationStatus =
            VerificationStatus.PENDING;

    @CreationTimestamp
    @Column(nullable = false, updatable = false, name = "uploaded_at")
    private LocalDateTime uploadedAt;
}
