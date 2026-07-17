package com.enterprise.lms.service;

import com.enterprise.lms.dto.response.DashboardResponse;

/**
 * Service defining high-level administrative functions and reporting widgets.
 */
public interface AdminService {

    DashboardResponse getDashboardStats();
}
