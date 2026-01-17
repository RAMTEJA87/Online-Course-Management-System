package com.college.erp.service;

import com.college.erp.dao.ReportDAO;
import com.college.erp.dao.UserDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.model.ActivityLog;
import com.college.erp.model.User;
import com.college.erp.model.enums.Role;
import com.college.erp.util.CSVExporter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class ReportService {

    private final ReportDAO reportDAO;
    private final UserDAO userDAO;
    private final AuthService authService;
    private final String defaultOutputDir;

    public ReportService(ReportDAO reportDAO, UserDAO userDAO, AuthService authService, String defaultOutputDir) {
        this.reportDAO = reportDAO;
        this.userDAO = userDAO;
        this.authService = authService;
        this.defaultOutputDir = defaultOutputDir;
    }

    public List<String[]> getStudentListReport(User actor) {
        authService.requireRole(actor, Role.ADMIN);
        return reportDAO.getStudentListReport();
    }

    public List<String[]> getSectionRosterReport(User actor, long sectionId) {
        authService.requireRole(actor, Role.ADMIN, Role.FACULTY);
        return reportDAO.getSectionRosterReport(sectionId);
    }

    public List<String[]> getFeeBalancesReport(User actor) {
        authService.requireRole(actor, Role.ADMIN);
        return reportDAO.getFeeBalancesReport();
    }

    public Path exportToCsv(User actor, String reportName, List<String[]> rows) {
        authService.requireRole(actor, Role.ADMIN, Role.FACULTY);
        try {
            return CSVExporter.export(defaultOutputDir, reportName, rows);
        } catch (IOException e) {
            throw new DatabaseException("Failed to export CSV report.", e);
        }
    }

    public List<ActivityLog> getRecentActivityLogs(User actor, int limit) {
        authService.requireRole(actor, Role.ADMIN);
        return userDAO.findRecentLogs(limit);
    }
}
