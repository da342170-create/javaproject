package com.timetable.exporters;

import com.timetable.timetable.Timetable;
import com.timetable.models.TimetableEntry;
import com.timetable.models.CourseTimetableEntry;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.io.File;

public class CSVExporter implements TimetableExporter {

    public enum ExportMode {
        FULL, STUDENT, FACULTY
    }

    private ExportMode mode = ExportMode.FULL;

    public void setMode(ExportMode mode) {
        this.mode = mode;
    }

    @Override
    public void export(Timetable timetable, String filePath) throws IOException {
        List<TimetableEntry> entries = timetable.getAllEntries();
        // Strict sort: Day/Time
        entries.sort((e1, e2) -> {
            int dayComp = getDayValue(e1.getSlot().getDay()) - getDayValue(e2.getSlot().getDay());
            if (dayComp != 0)
                return dayComp;
            return getTimeValue(e1.getSlot().getTime()) - getTimeValue(e2.getSlot().getTime());
        });

        // Output dir from filePath (assuming input is "..../output/timetable.csv")
        File file = new File(filePath);
        String parentDir = file.getParent();
        if (parentDir == null)
            parentDir = "."; // Safety

        // Logic based on Mode
        if (mode == ExportMode.FULL) {
            // Standard: All columns, Main File
            String rowFormat = "%-15s %-6s %-10s %-25s %-15s %-10s"; // Included Faculty (5th)
            writeEntries(entries, filePath, rowFormat, true);
        } else if (mode == ExportMode.STUDENT) {
            // Remove 5th option (Faculty)
            // Column 5 is Faculty. 
            // New Format: Slot, Room, CourseID, CourseName, StudentGroup
            String rowFormat = "%-15s %-6s %-10s %-25s %-10s"; // Adjusted widths/columns
            
            // "only student time table" -> Implies generating files for students.
            // I will generate the individual Student Group files.
            exportGroupFiles(entries, parentDir, rowFormat, false);
            System.out.println("Exported Student Group timetables to " + parentDir);

        } else if (mode == ExportMode.FACULTY) {
            // Remove 5th option (Faculty name)
            String rowFormat = "%-15s %-6s %-10s %-25s %-10s"; 
            
            // Generate Faculty Files
            exportFacultyFiles(entries, parentDir, rowFormat, false);
            System.out.println("Exported Faculty timetables to " + parentDir);
        }
    }

    private void exportGroupFiles(List<TimetableEntry> entries, String dir, String fmt, boolean includeFaculty) throws IOException {
        Set<String> groups = new HashSet<>();
        for (TimetableEntry e : entries) {
            if (e instanceof CourseTimetableEntry) {
                groups.add(((CourseTimetableEntry) e).getCourse().getStudentGroupId());
            }
        }

        for (String group : groups) {
            List<TimetableEntry> groupEntries = new ArrayList<>();
            for (TimetableEntry e : entries) {
                if (e instanceof CourseTimetableEntry) {
                    if (((CourseTimetableEntry) e).getCourse().getStudentGroupId().equals(group)) {
                        groupEntries.add(e);
                    }
                }
            }
            if (!groupEntries.isEmpty()) {
                String groupFile = dir + File.separator + "timetable_" + group + ".csv";
                writeEntries(groupEntries, groupFile, fmt, includeFaculty);
            }
        }
    }

    private void exportFacultyFiles(List<TimetableEntry> entries, String dir, String fmt, boolean includeFaculty) throws IOException {
        Set<String> faculties = new HashSet<>();
        for (TimetableEntry e : entries) {
            if (e instanceof CourseTimetableEntry) {
                CourseTimetableEntry cte = (CourseTimetableEntry) e;
                if (cte.getCourse().getFacultyId() != null) {
                    faculties.add(cte.getCourse().getFacultyId());
                }
            }
        }

        for (String facId : faculties) {
            List<TimetableEntry> facEntries = new ArrayList<>();
            for (TimetableEntry e : entries) {
                if (e instanceof CourseTimetableEntry) {
                    CourseTimetableEntry cte = (CourseTimetableEntry) e;
                    if (facId.equals(cte.getCourse().getFacultyId())) {
                        facEntries.add(e);
                    }
                }
            }
            if (!facEntries.isEmpty()) {
                String facFile = dir + File.separator + "timetable_Faculty_" + facId + ".csv";
                writeEntries(facEntries, facFile, fmt, includeFaculty);
            }
        }
    }

    private void writeEntries(List<TimetableEntry> entries, String filePath, String fmt, boolean includeFaculty) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // Write Header
            if (includeFaculty) {
                 writer.write(String.format(fmt, "Slot", "Room", "CourseID", "CourseName", "Faculty", "StudentGroup").trim());
            } else {
                 writer.write(String.format(fmt, "Slot", "Room", "CourseID", "CourseName", "StudentGroup").trim());
            }
            writer.newLine();
            writer.newLine(); 

            for (TimetableEntry entry : entries) {
                if (entry instanceof CourseTimetableEntry) {
                    CourseTimetableEntry cte = (CourseTimetableEntry) entry;
                    String fName = cte.getCourse().getFaculty() != null ? cte.getCourse().getFaculty().getName()
                            : cte.getCourse().getFacultyId();

                    String dayTime = cte.getSlot().getDay() + " " + cte.getSlot().getTime();
                    
                    String line;
                    if (includeFaculty) {
                        line = String.format(fmt,
                                dayTime,
                                cte.getRoom().getId(),
                                cte.getCourse().getId(),
                                cte.getCourse().getName(),
                                fName,
                                cte.getCourse().getStudentGroupId());
                    } else {
                         line = String.format(fmt,
                                dayTime,
                                cte.getRoom().getId(),
                                cte.getCourse().getId(),
                                cte.getCourse().getName(),
                                cte.getCourse().getStudentGroupId());
                    }
                    writer.write(line.trim());
                    writer.newLine();
                }
            }
        }
    }

    private int getDayValue(String day) {
        switch (day) {
            case "Mon":
                return 1;
            case "Tue":
                return 2;
            case "Wed":
                return 3;
            case "Thu":
                return 4;
            case "Fri":
                return 5;
            case "Sat":
                return 6;
            case "Sun":
                return 7;
            default:
                return 99;
        }
    }

    private int getTimeValue(String timeRange) {
        try {
            String start = timeRange.split("-")[0]; // "07:10"
            String[] parts = start.split(":");
            int hour = Integer.parseInt(parts[0]);
            if (hour < 7)
                hour += 12; // Heuristic for PM
            return hour * 60 + Integer.parseInt(parts[1]);
        } catch (Exception e) {
            return 9999;
        }
    }
}
