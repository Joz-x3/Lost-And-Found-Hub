package com.capstone.lostfound.controller;

import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.service.NotificationService;
import com.capstone.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    public String listNotifications(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("notifications", notificationService.getUserNotifications(user));
        return "notifications";
    }

    @GetMapping("/read/{id}")
    public String markAsRead(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        notificationService.markAsRead(id, user);
        return "redirect:/notifications";
    }
}
