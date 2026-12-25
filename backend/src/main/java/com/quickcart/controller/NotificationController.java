package com.quickcart.controller;

import com.quickcart.dto.Notice;
import com.quickcart.repository.NotificationRepository;
import com.quickcart.security.AuthUser;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class NotificationController {
    private final NotificationRepository notifications;

    public NotificationController(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @GetMapping("/api/notifications")
    public List<Notice> mine(@AuthenticationPrincipal AuthUser user) {
        var list = user.role().equals("OWNER")
                ? notifications.findByShopOwnerIdOrderByCreatedAtDesc(user.id())
                : notifications.findByCustomerIdOrderByCreatedAtDesc(user.id());
        return list.stream().limit(5).map(n -> new Notice(n.getMessage(), n.getCreatedAt())).toList();
    }
}
