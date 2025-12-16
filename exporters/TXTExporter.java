package com.timetable.exporters;

import com.timetable.timetable.Timetable;
import com.timetable.models.TimetableEntry;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class TXTExporter implements TimetableExporter {
    @Override
    public void export(Timetable timetable, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("TIMETABLE REPORT");
            writer.newLine();
            writer.write("=================");
            writer.newLine();

            List<TimetableEntry> entries = timetable.getAllEntries();
            // Sort entries? For now just dump.
            for (TimetableEntry entry : entries) {
                writer.write(entry.getDetails());
                writer.newLine();
            }
        }
    }
}
