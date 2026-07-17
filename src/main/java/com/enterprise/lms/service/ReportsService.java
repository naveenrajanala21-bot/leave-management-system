package com.enterprise.lms.service;

/**
 * Service orchestrating reporting utilities and exporting history logs.
 */
public interface ReportsService {

    byte[] generateLeaveReportCsv();
}
