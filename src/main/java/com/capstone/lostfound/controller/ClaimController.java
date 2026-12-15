package com.capstone.lostfound.controller;

import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.service.ClaimService;
import com.capstone.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/claims")
public class ClaimController {

    private final ClaimService claimService;
    private final UserService userService;

    public ClaimController(ClaimService claimService, UserService userService) {
        this.claimService = claimService;
        this.userService = userService;
    }

    @GetMapping("/my")
    public String myClaims(Authentication authentication, Model model) {
        User currentUser = userService.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("claims", claimService.getClaimsByClaimant(currentUser));
        return "my-claims";
    }

    @PostMapping("/submit/{foundItemId}")
    public String submitClaim(@PathVariable Long foundItemId,
                              @RequestParam("verificationAnswer") String verificationAnswer,
                              @RequestParam("claimantRollNo") String claimantRollNo,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            User claimant = userService.findByEmail(authentication.getName()).orElseThrow();
            claimService.submitClaim(foundItemId, claimant, verificationAnswer, claimantRollNo);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Ownership claim submitted! Status is now Pending Verification.");
            return "redirect:/claims/my";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/found-items/" + foundItemId;
        }
    }
}
