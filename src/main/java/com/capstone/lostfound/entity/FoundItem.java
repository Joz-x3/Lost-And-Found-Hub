package com.capstone.lostfound.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "found_items")
public class FoundItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String category;

    // Publicly visible general recognition details (non-sensitive)
    @Column(nullable = false, length = 1000)
    private String publicDescription;

    @Column(nullable = false)
    private String foundLocation;

    private LocalDate foundDate;

    // Confidential identifying features visible ONLY to administrators
    @Column(nullable = false, length = 1000)
    private String privateVerificationNotes;

    private String custodyDesk; // e.g., Library Admin Counter, Main Reception, Security Gate

    @Column(nullable = false)
    private String status; // FOUND, CLAIM_PENDING, VERIFIED, RETURNED

    private String imagePath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "finder_id", nullable = false)
    private User reportedBy;

    private LocalDateTime createdAt;

    public FoundItem() {
        this.createdAt = LocalDateTime.now();
        this.status = "FOUND";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPublicDescription() { return publicDescription; }
    public void setPublicDescription(String publicDescription) { this.publicDescription = publicDescription; }

    public String getFoundLocation() { return foundLocation; }
    public void setFoundLocation(String foundLocation) { this.foundLocation = foundLocation; }

    public LocalDate getFoundDate() { return foundDate; }
    public void setFoundDate(LocalDate foundDate) { this.foundDate = foundDate; }

    public String getPrivateVerificationNotes() { return privateVerificationNotes; }
    public void setPrivateVerificationNotes(String privateVerificationNotes) { this.privateVerificationNotes = privateVerificationNotes; }

    public String getCustodyDesk() { return custodyDesk; }
    public void setCustodyDesk(String custodyDesk) { this.custodyDesk = custodyDesk; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public User getReportedBy() { return reportedBy; }
    public void setReportedBy(User reportedBy) { this.reportedBy = reportedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
