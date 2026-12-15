package com.capstone.lostfound.controller;

import com.capstone.lostfound.entity.LostItem;
import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.service.LostItemService;
import com.capstone.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/lost-items")
public class LostItemController {

    private final LostItemService lostItemService;
    private final UserService userService;

    public LostItemController(LostItemService lostItemService, UserService userService) {
        this.lostItemService = lostItemService;
        this.userService = userService;
    }

    @GetMapping
    public String listLostItems(@RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String category,
                                @RequestParam(required = false) String location,
                                @RequestParam(required = false) String status,
                                Model model) {
        model.addAttribute("lostItems", lostItemService.searchLostItems(keyword, category, location, status));
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("location", location);
        model.addAttribute("status", status);
        return "lost-items";
    }

    @GetMapping("/new")
    public String showReportLostForm(Model model) {
        model.addAttribute("lostItem", new LostItem());
        model.addAttribute("pageTitle", "Report Lost Item");
        return "lost-item-form";
    }

    @PostMapping("/save")
    public String saveLostItem(@ModelAttribute("lostItem") LostItem lostItem,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (lostItem.getId() != null) {
            LostItem existing = lostItemService.getLostItemById(lostItem.getId())
                    .orElseThrow(() -> new RuntimeException("Lost item not found"));
            existing.setTitle(lostItem.getTitle());
            existing.setCategory(lostItem.getCategory());
            existing.setDescription(lostItem.getDescription());
            existing.setLostLocation(lostItem.getLostLocation());
            existing.setLostDate(lostItem.getLostDate());
            lostItemService.saveLostItem(existing);
            redirectAttributes.addFlashAttribute("successMessage", "Lost item report updated.");
        } else {
            lostItem.setReporter(currentUser);
            lostItem.setStatus("LOST");
            lostItemService.saveLostItem(lostItem);
            redirectAttributes.addFlashAttribute("successMessage", "Lost item report submitted to campus registry.");
        }
        return "redirect:/lost-items";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        LostItem lostItem = lostItemService.getLostItemById(id)
                .orElseThrow(() -> new RuntimeException("Lost item not found"));
        model.addAttribute("lostItem", lostItem);
        model.addAttribute("pageTitle", "Edit Lost Item Report");
        return "lost-item-form";
    }

    @GetMapping("/close/{id}")
    public String closeLostItem(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByEmail(authentication.getName()).orElseThrow();
        lostItemService.closeLostItem(id, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Lost item report closed.");
        return "redirect:/lost-items";
    }

    @GetMapping("/delete/{id}")
    public String deleteLostItem(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByEmail(authentication.getName()).orElseThrow();
        lostItemService.deleteLostItem(id, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Lost item report deleted.");
        return "redirect:/lost-items";
    }
}
