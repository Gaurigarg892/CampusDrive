package com.campusdrive.activity.repository;

import com.campusdrive.activity.entity.ActivityLog;
import com.campusdrive.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityLogRepository
        extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findByUserOrderByTimestampDesc(User user);
}