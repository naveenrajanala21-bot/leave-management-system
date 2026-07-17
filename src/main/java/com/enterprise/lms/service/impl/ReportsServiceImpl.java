package com.enterprise.lms.service.impl;

import com.enterprise.lms.entity.Leave;
import com.enterprise.lms.repository.LeaveRepository;
import com.enterprise.lms.service.ReportsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Generates CSV leave reports.
 */
@Service
@Slf4j
public class ReportsServiceImpl implements ReportsService {

    private final LeaveRepository leaveRepository;

    public ReportsServiceImpl(LeaveRepository leaveRepository) {
        this.leaveRepository = leaveRepository;
    }

    @Override
    public byte[] generateLeaveReportCsv() {
        log.info("Generating leave report CSV");
        List<Leave> leaves = leaveRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Employee,LeaveType,StartDate,EndDate,TotalDays,Status\n");
        for (Leave l : leaves) {
            String empName = l.getEmployee().getFirstName() + " " + l.getEmployee().getLastName();
            sb.append(l.getId()).append(",")
              .append(empName).append(",")
              .append(l.getLeaveType()).append(",")
              .append(l.getStartDate()).append(",")
              .append(l.getEndDate()).append(",")
              .append(l.getTotalDays()).append(",")
              .append(l.getStatus()).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
}
