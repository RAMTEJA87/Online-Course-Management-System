package com.college.erp.model;

public class Section {
    private Long sectionId;
    private Long semesterId;
    private String sectionName;
    private int capacity;

    public Section() {}

    public Section(Long sectionId, Long semesterId, String sectionName, int capacity) {
        this.sectionId = sectionId;
        this.semesterId = semesterId;
        this.sectionName = sectionName;
        this.capacity = capacity;
    }

    public Long getSectionId() { return sectionId; }
    public void setSectionId(Long sectionId) { this.sectionId = sectionId; }
    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
}
