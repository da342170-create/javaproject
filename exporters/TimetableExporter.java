package com.timetable.exporters;

import com.timetable.timetable.Timetable;
import java.io.IOException;

public interface TimetableExporter {
    void export(Timetable timetable, String filePath) throws IOException;
}
