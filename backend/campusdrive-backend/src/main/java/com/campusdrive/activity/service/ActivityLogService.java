package com.campusdrive.activity.service;

import com.campusdrive.activity.entity.ActivityLog;
import com.campusdrive.activity.repository.ActivityLogRepository;
import com.campusdrive.auth.entity.User;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ActivityLogService {

    private final ActivityLogRepository repository;

    public ActivityLogService(ActivityLogRepository repository) {
        this.repository = repository;
    }

    public void log(User user, String action, String fileName) {
        ActivityLog activity = new ActivityLog();

        activity.setUser(user);
        activity.setAction(action);
        activity.setFileName(fileName);

        repository.save(activity);
    }

    public List<ActivityLog> getMyActivities(User user) {
        return repository.findByUserOrderByTimestampDesc(user);
    }
}