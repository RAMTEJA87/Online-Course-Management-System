package com.college.erp.model;

public class Classroom {
    private Long classroomId;
    private String roomNumber;
    private String building;
    private int capacity;

    public Classroom() {}

    public Classroom(Long classroomId, String roomNumber, String building, int capacity) {
        this.classroomId = classroomId;
        this.roomNumber = roomNumber;
        this.building = building;
        this.capacity = capacity;
    }

    public Long getClassroomId() { return classroomId; }
    public void setClassroomId(Long classroomId) { this.classroomId = classroomId; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
}
