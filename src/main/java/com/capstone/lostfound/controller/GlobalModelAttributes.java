package com.capstone.lostfound.controller;

import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.service.NotificationService;
import com.capstone.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserService userService;
    private final NotificationService notificationService;

    public GlobalModelAttributes(UserService userService, NotificationService notificationService) {
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @ModelAttribute("currentUser")
    public User getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return userService.findByEmail(authentication.getName()).orElse(null);
    }

    @ModelAttribute("unreadNotifications")
    public long getUnreadNotificationCount(Authentication authentication) {
        User user = getCurrentUser(authentication);
        if (user == null) {
            return 0;
        }
        return notificationService.getUnreadCount(user);
    }
}
