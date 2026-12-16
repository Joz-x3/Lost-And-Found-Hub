package com.capstone.lostfound.controller;

import com.capstone.lostfound.entity.ClaimRequest;
import com.capstone.lostfound.service.ClaimService;
import com.capstone.lostfound.service.FoundItemService;
import com.capstone.lostfound.service.LostItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ClaimService claimService;
    private final FoundItemService foundItemService;
    private final LostItemService lostItemService;

    public AdminController(ClaimService claimService,
                           FoundItemService foundItemService,
                           LostItemService lostItemService) {
        this.claimService = claimService;
        this.foundItemService = foundItemService;
        this.lostItemService = lostItemService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("pendingClaims", claimService.getPendingClaims());
        model.addAttribute("approvedClaims", claimService.getApprovedClaimsReadyForHandover());
        model.addAttribute("allClaims", claimService.getAllClaims());
        model.addAttribute("foundItems", foundItemService.getAllFoundItems());
        model.addAttribute("lostItems", lostItemService.getAllLostItems());
        return "admin-dashboard";
    }

    @GetMapping("/claims/{id}")
    public String inspectClaim(@PathVariable Long id, Model model) {
        ClaimRequest claim = claimService.getClaimById(id)
                .orElseThrow(() -> new RuntimeException("Claim not found with id: " + id));
        model.addAttribute("claim", claim);
        return "admin-claim-review";
    }

    @PostMapping("/claims/{id}/approve")
    public String approveClaim(@PathVariable Long id,
                               @RequestParam(required = false, defaultValue = "Ownership proof verified.") String remarks,
                               RedirectAttributes redirectAttributes) {
        claimService.approveClaim(id, remarks);
        redirectAttributes.addFlashAttribute("successMessage",
                "Claim approved! Claimant has been notified to collect the item.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/claims/{id}/reject")
    public String rejectClaim(@PathVariable Long id,
                              @RequestParam(required = false, defaultValue = "Verification details did not match.") String remarks,
                              RedirectAttributes redirectAttributes) {
        claimService.rejectClaim(id, remarks);
        redirectAttributes.addFlashAttribute("successMessage", "Claim rejected.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/found-items/{id}/return")
    public String markReturned(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        claimService.markItemReturned(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Item marked as RETURNED. Handover logged successfully.");
        return "redirect:/admin/dashboard";
    }
}
