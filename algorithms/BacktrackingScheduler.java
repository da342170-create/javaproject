package com.timetable.algorithms;

import com.timetable.timetable.ScheduleGenerator;
import com.timetable.timetable.Timetable;
import com.timetable.models.*;
import com.timetable.validation.ClashPolicy;
import com.timetable.exceptions.TimeClashException;
import java.util.List;
import java.util.Map;

public class BacktrackingScheduler implements ScheduleGenerator {
    private List<ClashPolicy> clashPolicies;
    private List<Slot> allSlots;
    private List<Room> allRooms;
    private Map<String, Integer> enrollments;

    public BacktrackingScheduler(List<ClashPolicy> clashPolicies, Map<String, Integer> enrollments) {
        this.clashPolicies = clashPolicies;
        this.enrollments = enrollments;
    }

    @Override
    public Timetable generate(List<Course> courses, List<Room> rooms, List<Slot> slots) throws Exception {
        this.allRooms = rooms;
        this.allSlots = slots;
        Timetable timetable = new Timetable();

        if (solve(timetable, courses, 0)) {
            return timetable;
        } else {
            throw new TimeClashException("Unable to generate valid timetable using backtracking.");
        }
    }

    private boolean solve(Timetable timetable, List<Course> courses, int index) {
        if (index >= courses.size()) {
            return true; // All courses scheduled
        }

        Course currentCourse = courses.get(index);

        for (Slot slot : allSlots) {
            for (Room room : allRooms) {
                if (currentCourse.getRoomId() != null && !currentCourse.getRoomId().equals(room.getId())) {
                    continue;
                }

                // Check capacity
                if (enrollments != null && enrollments.containsKey(currentCourse.getStudentGroupId())) {
                    int requiredSize = enrollments.get(currentCourse.getStudentGroupId());
                    if (room.getCapacity() < requiredSize) {
                        continue; // Room too small
                    }
                }

                TimetableEntry attempt = new CourseTimetableEntry(slot, room, currentCourse);

                if (!hasClashes(timetable, attempt)) {
                    timetable.addEntry(attempt);

                    if (solve(timetable, courses, index + 1)) {
                        return true;
                    }

                    // Backtrack
                    timetable.getEntriesAt(slot).remove(attempt);
                }
            }
        }

        return false;
    }

    private boolean hasClashes(Timetable timetable, TimetableEntry newEntry) {
        for (ClashPolicy policy : clashPolicies) {
            if (policy.hasClash(timetable, newEntry))
                return true;
        }
        return false;
    }
}
