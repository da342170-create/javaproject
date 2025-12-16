package com.timetable.models;

public class Course {
    private String id;
    private String name;
    private String facultyId;
    private String roomId; // Preference or requirement, can be null
    private int duration; // in hours or slots
    private String studentGroupId;

    public Course(String id, String name, String facultyId, String roomId, int duration, String studentGroupId) {
        this.id = id;
        this.name = name;
        this.facultyId = facultyId;
        this.roomId = roomId;
        this.duration = duration;
        this.studentGroupId = studentGroupId;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getFacultyId() {
        return facultyId;
    }

    public String getRoomId() {
        return roomId;
    }

    public int getDuration() {
        return duration;
    }

    public String getStudentGroupId() {
        return studentGroupId;
    }

    private Faculty faculty;

    public void setFaculty(Faculty faculty) {
        this.faculty = faculty;
    }

    public Faculty getFaculty() {
        return faculty;
    }

    @Override
    public String toString() {
        return "Course{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", facultyId='" + facultyId + '\'' +
                ", roomId='" + roomId + '\'' +
                ", duration=" + duration +
                ", studentGroupId='" + studentGroupId + '\'' +
                '}';
    }
}
