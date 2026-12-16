package com.capstone.lostfound.controller;

import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.service.ClaimService;
import com.capstone.lostfound.service.FoundItemService;
import com.capstone.lostfound.service.LostItemService;
import com.capstone.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;
    private final LostItemService lostItemService;
    private final FoundItemService foundItemService;
    private final ClaimService claimService;

    public AuthController(UserService userService,
                          LostItemService lostItemService,
                          FoundItemService foundItemService,
                          ClaimService claimService) {
        this.userService = userService;
        this.lostItemService = lostItemService;
        this.foundItemService = foundItemService;
        this.claimService = claimService;
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/dashboard";
        }
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, RedirectAttributes redirectAttributes) {
        try {
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please log in.");
            return "redirect:/login";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User currentUser = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("ADMIN".equals(currentUser.getRole()) || "STAFF".equals(currentUser.getRole())) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("myLostItems", lostItemService.getLostItemsByReporter(currentUser));
        model.addAttribute("myFoundItems", foundItemService.getFoundItemsByFinder(currentUser));
        model.addAttribute("myClaims", claimService.getClaimsByClaimant(currentUser));
        model.addAttribute("recentFoundItems", foundItemService.getActiveFoundItems());
        return "dashboard";
    }
}
