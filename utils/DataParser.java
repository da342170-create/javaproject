package com.timetable.utils;

import com.timetable.models.Course;
import com.timetable.models.Faculty;
import com.timetable.models.Room;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataParser {

    public static List<Course> parseCourses(List<String> lines) {
        List<Course> courses = new ArrayList<>();
        for (String line : lines) {
            // Skip header if present
            if (line.toLowerCase().startsWith("courseid")) continue;
            
            String[] parts = line.split(",");
            if (parts.length >= 6) {
                // id, name, facultyId, roomId (opt), duration, studentGroupId
                String id = parts[0].trim();
                String name = parts[1].trim();
                String facultyId = parts[2].trim();
                String roomId = parts[3].trim();
                if (roomId.equals("null") || roomId.isEmpty())
                    roomId = null;
                int duration = Integer.parseInt(parts[4].trim());
                String studentGroupId = parts[5].trim();
                courses.add(new Course(id, name, facultyId, roomId, duration, studentGroupId));
            }
        }
        return courses;
    }

    public static List<Room> parseRooms(List<String> lines) {
        List<Room> rooms = new ArrayList<>();
        for (String line : lines) {
            // Skip header if present
            if (line.toLowerCase().startsWith("roomid")) continue;
            
            String[] parts = line.split(",");
            if (parts.length >= 2) {
                String id = parts[0].trim();
                int capacity = Integer.parseInt(parts[1].trim());
                rooms.add(new Room(id, capacity));
            }
        }
        return rooms;
    }

    public static List<Faculty> parseFaculty(List<String> lines) {
        List<Faculty> facultyList = new ArrayList<>();
        for (String line : lines) {
            // Skip header if present
            if (line.toLowerCase().startsWith("facultyid")) continue;
            
            String[] parts = line.split(",");
            if (parts.length >= 2) {
                String id = parts[0].trim();
                String name = parts[1].trim();
                facultyList.add(new Faculty(id, name));
            }
        }
        return facultyList;
    }

    public static Map<String, Integer> parseEnrollments(List<String> lines) {
        Map<String, Integer> enrollments = new HashMap<>();
        for (String line : lines) {
            // Skip header if present
            if (line.toLowerCase().startsWith("groupid")) continue;
            
            String[] parts = line.split(",");
            if (parts.length >= 2) {
                String groupId = parts[0].trim();
                int count = Integer.parseInt(parts[1].trim());
                enrollments.put(groupId, count);
            }
        }
        return enrollments;
    }
}
