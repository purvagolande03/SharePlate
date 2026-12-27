package com.shareplate.service;

import com.shareplate.dao.ActivityLogDao;
import com.shareplate.model.ActivityLog;
import java.time.LocalDateTime;
import java.util.List;

public class ActivityLogService {
    private ActivityLogDao logDao;

    public ActivityLogService() {
        this.logDao = new ActivityLogDao();
    }

    public List<ActivityLog> getAllLogs() {
        return logDao.findAll();
    }

    public List<ActivityLog> getRecentLogs(int limit) {
        return logDao.findRecent(limit);
    }

    public void log(int userId, String action, String entityType, int entityId) {
        ActivityLog log = new ActivityLog();
        log.setUserId(userId);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setTimestamp(LocalDateTime.now());
        
        logDao.save(log);
    }
}
