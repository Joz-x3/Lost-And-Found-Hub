package com.capstone.lostfound.controller;

import com.capstone.lostfound.entity.FoundItem;
import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.service.FileUploadService;
import com.capstone.lostfound.service.FoundItemService;
import com.capstone.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/found-items")
public class FoundItemController {

    private final FoundItemService foundItemService;
    private final UserService userService;
    private final FileUploadService fileUploadService;

    public FoundItemController(FoundItemService foundItemService,
                               UserService userService,
                               FileUploadService fileUploadService) {
        this.foundItemService = foundItemService;
        this.userService = userService;
        this.fileUploadService = fileUploadService;
    }

    @GetMapping
    public String listFoundItems(@RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) String category,
                                 @RequestParam(required = false) String location,
                                 @RequestParam(required = false) String status,
                                 Model model) {
        model.addAttribute("foundItems", foundItemService.searchFoundItems(keyword, category, location, status));
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("location", location);
        model.addAttribute("status", status);
        return "found-items";
    }

    @GetMapping("/new")
    public String showReportFoundForm(Model model) {
        model.addAttribute("foundItem", new FoundItem());
        model.addAttribute("pageTitle", "Register Found Item");
        return "found-item-form";
    }

    @PostMapping("/save")
    public String saveFoundItem(@ModelAttribute("foundItem") FoundItem foundItem,
                                @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            String uploadedPath = fileUploadService.saveImage(imageFile);
            foundItem.setReportedBy(currentUser);
            foundItem.setStatus("FOUND");
            foundItem.setImagePath(uploadedPath);
            foundItemService.saveFoundItem(foundItem);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Found item registered! Private verification clues are hidden from public view.");
            return "redirect:/found-items";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/found-items/new";
        }
    }

    @GetMapping("/{id}")
    public String viewFoundItemDetails(@PathVariable Long id, Model model) {
        FoundItem item = foundItemService.getFoundItemById(id)
                .orElseThrow(() -> new RuntimeException("Found item not found with id: " + id));
        model.addAttribute("item", item);
        return "found-item-detail";
    }

    @GetMapping("/delete/{id}")
    public String deleteFoundItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        foundItemService.deleteFoundItem(id);
        redirectAttributes.addFlashAttribute("successMessage", "Found item listing removed.");
        return "redirect:/found-items";
    }
}
