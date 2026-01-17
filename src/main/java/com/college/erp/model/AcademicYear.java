package com.college.erp.model;

import java.time.LocalDate;

public class AcademicYear {
    private Long academicYearId;
    private String yearName;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean current;

    public AcademicYear() {}

    public AcademicYear(Long academicYearId, String yearName, LocalDate startDate, LocalDate endDate, boolean current) {
        this.academicYearId = academicYearId;
        this.yearName = yearName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.current = current;
    }

    public Long getAcademicYearId() { return academicYearId; }
    public void setAcademicYearId(Long academicYearId) { this.academicYearId = academicYearId; }
    public String getYearName() { return yearName; }
    public void setYearName(String yearName) { this.yearName = yearName; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public boolean isCurrent() { return current; }
    public void setCurrent(boolean current) { this.current = current; }
}
