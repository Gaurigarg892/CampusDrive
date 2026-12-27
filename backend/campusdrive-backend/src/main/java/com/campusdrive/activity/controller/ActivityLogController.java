package com.campusdrive.activity.controller;

import com.campusdrive.activity.service.ActivityLogService;
import com.campusdrive.auth.entity.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activity")
public class ActivityLogController {

    private final ActivityLogService service;

    public ActivityLogController(ActivityLogService service) {
        this.service = service;
    }

    @GetMapping
    public List<Map<String, Object>> getMyActivities(
            @AuthenticationPrincipal User user) {

        return service.getMyActivities(user)
                .stream()
                .map(activity -> Map.<String, Object>of(
                        "id", activity.getId(),
                        "action", activity.getAction(),
                        "fileName", activity.getFileName(),
                        "timestamp", activity.getTimestamp()
                ))
                .toList();
    }
}