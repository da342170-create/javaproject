package com.timetable.models;

public class CourseTimetableEntry extends TimetableEntry {
    private Course course;

    public CourseTimetableEntry(Slot slot, Room room, Course course) {
        super(slot, room);
        this.course = course;
    }

    public Course getCourse() {
        return course;
    }

    @Override
    public String getDetails() {
        String facultyName = course.getFaculty() != null ? course.getFaculty().getName() : course.getFacultyId();
        return String.format("%s | %s | %s | %s | %s", slot, room.getId(), course.getId(), course.getName(),
                facultyName);
    }
}
