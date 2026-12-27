package com.shareplate.service;

import com.shareplate.dao.DashboardDao;
import com.shareplate.model.DashboardStats;

public class DashboardService {
    private DashboardDao dashboardDao;

    public DashboardService() {
        this.dashboardDao = new DashboardDao();
    }

    public DashboardStats getStats() {
        return dashboardDao.getStats();
    }
}
