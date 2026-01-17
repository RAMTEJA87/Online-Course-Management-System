package com.college.erp.dao;

import java.util.List;

public interface ReportDAO {
    List<String[]> getStudentListReport();
    List<String[]> getSectionRosterReport(long sectionId);
    List<String[]> getFeeBalancesReport();
}
