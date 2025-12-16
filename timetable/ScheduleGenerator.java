package com.timetable.timetable;

import com.timetable.models.Course;
import com.timetable.models.Room;
import com.timetable.models.Slot;
import java.util.List;

public interface ScheduleGenerator {
    Timetable generate(List<Course> courses, List<Room> rooms, List<Slot> slots) throws Exception;
}
