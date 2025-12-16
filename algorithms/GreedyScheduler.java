package com.timetable.algorithms;

import com.timetable.timetable.ScheduleGenerator;
import com.timetable.timetable.Timetable;
import com.timetable.models.*;
import com.timetable.exceptions.*;
import java.util.List;
import java.util.Map;

public class GreedyScheduler implements ScheduleGenerator {

    public GreedyScheduler() {
    }

    @Override
    public Timetable generate(List<Course> courses, List<Room> rooms, List<Slot> slots) throws Exception {
        Timetable timetable = new Timetable();

        // Strict Requirement: 6 days * 3 slots = 18 slots total.
        // User logic: dayIndex = i / 3, slotIndex = i % 3
        String[] days = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat" };

        // Map day -> list of slots (sorted by time)
        Map<String, List<Slot>> slotsByDay = new java.util.HashMap<>();
        for (Slot s : slots) {
            slotsByDay.computeIfAbsent(s.getDay(), k -> new java.util.ArrayList<>()).add(s);
        }

        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);

            int dayIndex = i / 3;
            int slotIndex = i % 3;

            if (dayIndex >= 6) {
                throw new ScheduleFullException("Schedule Full! Capacity is 18 courses (6 days * 3 slots). Course "
                        + course.getId() + " could not be scheduled.");
            }

            String dayName = days[dayIndex];
            List<Slot> daySlots = slotsByDay.get(dayName);

            if (daySlots == null || daySlots.isEmpty()) {
                throw new Exception("Configuration Error: No slots defined for " + dayName);
            }

            // Allow wrapping if daySlots < 3? Prompt says "SlotTimes = {3 items}".
            // We assume daySlots has at least 3 items or exactly 3 items.
            if (slotIndex >= daySlots.size()) {
                throw new Exception("Configuration Error: Not enough slots for " + dayName);
            }
            Slot slot = daySlots.get(slotIndex);

            // Assign Room strictly sequentially or round robin to ensure variety as per
            // output example
            Room room = rooms.get(i % rooms.size());

            TimetableEntry entry = new CourseTimetableEntry(slot, room, course);
            timetable.addEntry(entry);
        }

        return timetable;
    }
}
