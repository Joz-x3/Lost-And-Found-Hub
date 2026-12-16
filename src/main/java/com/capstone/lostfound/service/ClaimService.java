package com.capstone.lostfound.service;

import com.capstone.lostfound.entity.ClaimRequest;
import com.capstone.lostfound.entity.FoundItem;
import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.repository.ClaimRequestRepository;
import com.capstone.lostfound.repository.FoundItemRepository;
import com.capstone.lostfound.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ClaimService {

    private final ClaimRequestRepository claimRequestRepository;
    private final FoundItemRepository foundItemRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ClaimService(ClaimRequestRepository claimRequestRepository,
                        FoundItemRepository foundItemRepository,
                        UserRepository userRepository,
                        NotificationService notificationService) {
        this.claimRequestRepository = claimRequestRepository;
        this.foundItemRepository = foundItemRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ClaimRequest submitClaim(Long foundItemId, User claimant, String verificationAnswer, String rollNo) {
        FoundItem foundItem = foundItemRepository.findById(foundItemId)
                .orElseThrow(() -> new RuntimeException("Found item not found with id: " + foundItemId));

        if ("RETURNED".equals(foundItem.getStatus()) || "VERIFIED".equals(foundItem.getStatus())) {
            throw new RuntimeException("This item has already been verified for an owner or returned.");
        }

        if ("ADMIN".equals(claimant.getRole())) {
            throw new RuntimeException("Administrators cannot submit ownership claims.");
        }

        if (foundItem.getReportedBy().getId().equals(claimant.getId())) {
            throw new RuntimeException("You cannot claim an item that you registered as found.");
        }

        boolean alreadyClaimed = claimRequestRepository.existsByFoundItemAndClaimantAndStatusIn(
                foundItem, claimant, List.of("PENDING_VERIFICATION", "APPROVED"));
        if (alreadyClaimed) {
            throw new RuntimeException("You already have an active claim for this item.");
        }

        ClaimRequest claim = new ClaimRequest();
        claim.setFoundItem(foundItem);
        claim.setClaimant(claimant);
        claim.setVerificationAnswer(verificationAnswer);
        claim.setClaimantRollNo(rollNo);
        claim.setStatus("PENDING_VERIFICATION");

        foundItem.setStatus("CLAIM_PENDING");
        foundItemRepository.save(foundItem);

        ClaimRequest saved = claimRequestRepository.save(claim);

        // Notify admins and office staff about the new claim
        for (User admin : userRepository.findByRole("ADMIN")) {
            notificationService.notifyUser(admin,
                    "New ownership claim submitted by " + claimant.getFullName() +
                    " for item: " + foundItem.getTitle());
        }
        for (User staff : userRepository.findByRole("STAFF")) {
            notificationService.notifyUser(staff,
                    "New ownership claim submitted by " + claimant.getFullName() +
                    " for item: " + foundItem.getTitle());
        }
        notificationService.notifyUser(claimant,
                "Your claim for '" + foundItem.getTitle() + "' has been submitted and is Pending Verification.");

        return saved;
    }

    @Transactional
    public void approveClaim(Long claimId, String remarks) {
        ClaimRequest claim = claimRequestRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found with id: " + claimId));

        claim.setStatus("APPROVED");
        claim.setAdminRemarks(remarks);
        claim.setReviewedAt(LocalDateTime.now());
        claimRequestRepository.save(claim);

        FoundItem item = claim.getFoundItem();
        item.setStatus("VERIFIED");
        foundItemRepository.save(item);

        // Reject other pending claims for the same item
        for (ClaimRequest other : claimRequestRepository.findByFoundItem(item)) {
            if (!other.getId().equals(claimId) && "PENDING_VERIFICATION".equals(other.getStatus())) {
                other.setStatus("REJECTED");
                other.setAdminRemarks("Another claimant's ownership proof was verified.");
                other.setReviewedAt(LocalDateTime.now());
                claimRequestRepository.save(other);
                notificationService.notifyUser(other.getClaimant(),
                        "Your claim for '" + item.getTitle() + "' was rejected after verification.");
            }
        }

        String desk = (item.getCustodyDesk() != null && !item.getCustodyDesk().isBlank())
                ? item.getCustodyDesk() : "Campus Lost & Found Desk";
        notificationService.notifyUser(claim.getClaimant(),
                "Claim APPROVED for '" + item.getTitle() + "'! Please bring your College ID to " + desk + " for handover.");
    }

    @Transactional
    public void rejectClaim(Long claimId, String remarks) {
        ClaimRequest claim = claimRequestRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found with id: " + claimId));

        claim.setStatus("REJECTED");
        claim.setAdminRemarks(remarks);
        claim.setReviewedAt(LocalDateTime.now());
        claimRequestRepository.save(claim);

        FoundItem item = claim.getFoundItem();
        boolean hasOtherPending = claimRequestRepository.findByFoundItem(item).stream()
                .anyMatch(c -> "PENDING_VERIFICATION".equals(c.getStatus()));
        if (!hasOtherPending && "CLAIM_PENDING".equals(item.getStatus())) {
            item.setStatus("FOUND");
            foundItemRepository.save(item);
        }

        notificationService.notifyUser(claim.getClaimant(),
                "Your claim for '" + item.getTitle() + "' was rejected. Reason: " + remarks);
    }

    @Transactional
    public void markItemReturned(Long foundItemId) {
        FoundItem item = foundItemRepository.findById(foundItemId)
                .orElseThrow(() -> new RuntimeException("Found item not found with id: " + foundItemId));
        item.setStatus("RETURNED");
        foundItemRepository.save(item);

        for (ClaimRequest claim : claimRequestRepository.findByFoundItem(item)) {
            if ("APPROVED".equals(claim.getStatus())) {
                claim.setStatus("RETURNED");
                claimRequestRepository.save(claim);
                notificationService.notifyUser(claim.getClaimant(),
                        "Handover complete! '" + item.getTitle() + "' has been marked as RETURNED.");
            }
        }
        notificationService.notifyUser(item.getReportedBy(),
                "Thank you! The item you found ('" + item.getTitle() + "') has been safely returned to its owner.");
    }

    public List<ClaimRequest> getClaimsByClaimant(User claimant) {
        return claimRequestRepository.findByClaimantOrderBySubmittedAtDesc(claimant);
    }

    public List<ClaimRequest> getAllClaims() {
        return claimRequestRepository.findAllByOrderBySubmittedAtDesc();
    }

    public List<ClaimRequest> getPendingClaims() {
        return claimRequestRepository.findByStatusOrderBySubmittedAtDesc("PENDING_VERIFICATION");
    }

    public List<ClaimRequest> getApprovedClaimsReadyForHandover() {
        return claimRequestRepository.findByStatusOrderBySubmittedAtDesc("APPROVED");
    }

    public Optional<ClaimRequest> getClaimById(Long id) {
        return claimRequestRepository.findById(id);
    }
}
