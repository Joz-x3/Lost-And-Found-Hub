package com.capstone.lostfound.repository;

import com.capstone.lostfound.entity.ClaimRequest;
import com.capstone.lostfound.entity.FoundItem;
import com.capstone.lostfound.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimRequestRepository extends JpaRepository<ClaimRequest, Long> {

    List<ClaimRequest> findByClaimantOrderBySubmittedAtDesc(User claimant);

    List<ClaimRequest> findByStatusOrderBySubmittedAtDesc(String status);

    List<ClaimRequest> findAllByOrderBySubmittedAtDesc();

    boolean existsByFoundItemAndClaimantAndStatusIn(FoundItem foundItem, User claimant, List<String> statuses);

    List<ClaimRequest> findByFoundItem(FoundItem foundItem);
}
