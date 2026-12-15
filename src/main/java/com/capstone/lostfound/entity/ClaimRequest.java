package com.capstone.lostfound.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "claim_requests")
public class ClaimRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "found_item_id", nullable = false)
    private FoundItem foundItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claimant_id", nullable = false)
    private User claimant;

    // Private ownership proof submitted by claimant
    @Column(nullable = false, length = 1000)
    private String verificationAnswer;

    @Column(nullable = false)
    private String claimantRollNo;

    @Column(nullable = false)
    private String status; // PENDING_VERIFICATION, APPROVED, REJECTED, RETURNED

    @Column(length = 500)
    private String adminRemarks;

    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;

    public ClaimRequest() {
        this.submittedAt = LocalDateTime.now();
        this.status = "PENDING_VERIFICATION";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public FoundItem getFoundItem() { return foundItem; }
    public void setFoundItem(FoundItem foundItem) { this.foundItem = foundItem; }

    public User getClaimant() { return claimant; }
    public void setClaimant(User claimant) { this.claimant = claimant; }

    public String getVerificationAnswer() { return verificationAnswer; }
    public void setVerificationAnswer(String verificationAnswer) { this.verificationAnswer = verificationAnswer; }

    public String getClaimantRollNo() { return claimantRollNo; }
    public void setClaimantRollNo(String claimantRollNo) { this.claimantRollNo = claimantRollNo; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAdminRemarks() { return adminRemarks; }
    public void setAdminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
}
