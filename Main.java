package com.timetable;

import com.timetable.algorithms.BacktrackingScheduler;
import com.timetable.algorithms.GreedyScheduler;
import com.timetable.exporters.ExporterFactory;
import com.timetable.exporters.TimetableExporter;
import com.timetable.models.Course;
import com.timetable.models.Faculty;
import com.timetable.models.Room;
import com.timetable.models.Slot;
import com.timetable.timetable.ClashDetector;
import com.timetable.timetable.ScheduleGenerator;
import com.timetable.timetable.Timetable;
import com.timetable.utils.DataParser;
import com.timetable.utils.FileLoader;
import com.timetable.validation.ClashPolicy;
import com.timetable.validation.FacultyClashPolicy;
import com.timetable.validation.RoomClashPolicy;
import com.timetable.validation.StudentGroupClashPolicy;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final String DATA_DIR = "d:/course-timetabling/data/";
    private static final String OUTPUT_DIR = "d:/course-timetabling/output/";

    private static List<Course> courses;
    private static List<Room> rooms;
    private static List<Faculty> faculty;
    private static Map<String, Integer> enrollments;
    private static Timetable currentTimetable;
    private static List<Slot> slots; // defined dynamically or loaded?

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        loadData();

        // Define standard slots (hardcoded for now as per prompt implied or we could
        // load them)
        // Prompt says "Slot = (day, period)".
        slots = new ArrayList<>();
        String[] days = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat" };
        String[] times = { "07:10-08:50", "09:20-11:00", "11:10-01:00" };
        for (String day : days) {
            for (String time : times) {
                slots.add(new Slot(day, time));
            }
        }

        while (true) {
            System.out.println("\n--- Course Timetabling System ---");
            System.out.println("1. Generate Timetable");
            System.out.println("2. Validate Timetable");
            System.out.println("3. List Clashes");
            System.out.println("4. Export Schedule");
            System.out.println("5. Display Timetables");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        generateTimetable();
                        break;
                    case "2":
                        validateTimetable();
                        break;
                    case "3":
                        listClashes();
                        break;
                    case "4":
                        exportSchedule(scanner);
                        break;
                    case "5":
                        displayTimetables(scanner);
                        break;
                    case "6":
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private static void loadData() {
        try {
            System.out.println("Loading data...");
            courses = DataParser.parseCourses(FileLoader.loadLines(DATA_DIR + "courses.csv"));
            rooms = DataParser.parseRooms(FileLoader.loadLines(DATA_DIR + "rooms.csv"));
            faculty = DataParser.parseFaculty(FileLoader.loadLines(DATA_DIR + "faculty.csv"));
            enrollments = DataParser.parseEnrollments(FileLoader.loadLines(DATA_DIR + "enrollments.csv"));
            System.out.println("Data loaded successfully.");
            System.out.println("Courses: " + courses.size());
            System.out.println("Rooms: " + rooms.size());
            System.out.println("Faculty: " + faculty.size());

            // Link Faculty objects to Courses
            Map<String, Faculty> facultyMap = new java.util.HashMap<>();
            for (Faculty f : faculty) {
                facultyMap.put(f.getId(), f);
            }
            for (Course c : courses) {
                if (facultyMap.containsKey(c.getFacultyId())) {
                    c.setFaculty(facultyMap.get(c.getFacultyId()));
                } else {
                    System.out
                            .println("Warning: Course " + c.getId() + " refers to unknown faculty " + c.getFacultyId());
                }
            }
        } catch (Exception e) {
            System.out.println("Failed to load data: " + e.getMessage());
            System.out.println("Make sure files exist in " + DATA_DIR);
        }
    }

    private static void generateTimetable() {
        if (courses == null || courses.isEmpty()) {
            System.out.println("No data loaded.");
            return;
        }

        List<ClashPolicy> policies = Arrays.asList(
                new FacultyClashPolicy(),
                new RoomClashPolicy(),
                new StudentGroupClashPolicy());

        System.out.println("creating TimeTable...");
        ScheduleGenerator scheduler = new GreedyScheduler();
        try {
            currentTimetable = scheduler.generate(courses, rooms, slots);
            System.out.println("Timetable generated successfully using Greedy Algorithm.");
        } catch (Exception e) {
            System.out.println("Greedy failed: " + e.getMessage());
            System.out.println("Attempting Backtracking...");
            scheduler = new BacktrackingScheduler(policies, enrollments);
            try {
                currentTimetable = scheduler.generate(courses, rooms, slots);
                System.out.println("Timetable generated successfully using Backtracking.");
            } catch (Exception ex) {
                System.out.println("Backtracking failed: " + ex.getMessage());
            }
        }
    }

    private static void validateTimetable() {
        if (currentTimetable == null) {
            System.out.println("No timetable generated yet.");
            return;
        }

        List<ClashPolicy> policies = Arrays.asList(
                new FacultyClashPolicy(),
                new RoomClashPolicy(),
                new StudentGroupClashPolicy());
        ClashDetector detector = new ClashDetector(policies);
        List<String> clashes = detector.detectClashes(currentTimetable);

        if (clashes.isEmpty()) {
            System.out.println("Validation Successful: No clashes found.");
        } else {
            System.out.println("Validation Failed: " + clashes.size() + " clashes found.");
        }
    }

    private static void listClashes() {
        if (currentTimetable == null) {
            System.out.println("No timetable generated yet.");
            return;
        }
        List<ClashPolicy> policies = Arrays.asList(
                new FacultyClashPolicy(),
                new RoomClashPolicy(),
                new StudentGroupClashPolicy());
        ClashDetector detector = new ClashDetector(policies);
        List<String> clashes = detector.detectClashes(currentTimetable);

        if (clashes.isEmpty()) {
            System.out.println("No clashes found.");
        } else {
            System.out.println("--- CLASHES ---");
            for (String clash : clashes) {
                System.out.println(clash);
            }
        }
    }

    private static void exportSchedule(Scanner scanner) {
        if (currentTimetable == null) {
            System.out.println("No timetable generated yet.");
            return;
        }

        try {
            new File(OUTPUT_DIR).mkdirs();

            System.out.println("Select export type:");
            System.out.println("1. Full Timetable");
            System.out.println("2. Student Timetable Only");
            System.out.println("3. Faculty Timetable Only");
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine();

            TimetableExporter exporter = ExporterFactory.getExporter("csv");
            if (exporter instanceof com.timetable.exporters.CSVExporter) {
                com.timetable.exporters.CSVExporter csvExporter = (com.timetable.exporters.CSVExporter) exporter;
                if ("1".equals(choice)) {
                    csvExporter.setMode(com.timetable.exporters.CSVExporter.ExportMode.FULL);
                    csvExporter.export(currentTimetable, OUTPUT_DIR + "timetable.csv");
                    System.out.println("Exported Full Timetable to " + OUTPUT_DIR + "timetable.csv");
                } else if ("2".equals(choice)) {
                    csvExporter.setMode(com.timetable.exporters.CSVExporter.ExportMode.STUDENT);
                    csvExporter.export(currentTimetable, OUTPUT_DIR + "timetable.csv"); // Will generate group files
                } else if ("3".equals(choice)) {
                    csvExporter.setMode(com.timetable.exporters.CSVExporter.ExportMode.FACULTY);
                    csvExporter.export(currentTimetable, OUTPUT_DIR + "timetable.csv"); // Will generate faculty files
                } else {
                     System.out.println("Invalid choice. Defaulting to Full.");
                     csvExporter.setMode(com.timetable.exporters.CSVExporter.ExportMode.FULL);
                     csvExporter.export(currentTimetable, OUTPUT_DIR + "timetable.csv");
                }
            } else {
                 exporter.export(currentTimetable, OUTPUT_DIR + "timetable.csv");
            }

            // Export Clashes Report (Always do this as per original flow?)
            List<ClashPolicy> policies = Arrays.asList(
                    new FacultyClashPolicy(),
                    new RoomClashPolicy(),
                    new StudentGroupClashPolicy());
            ClashDetector detector = new ClashDetector(policies);
            List<String> clashes = detector.detectClashes(currentTimetable);

            java.io.BufferedWriter writer = new java.io.BufferedWriter(
                    new java.io.FileWriter(OUTPUT_DIR + "clashes.txt"));
            if (clashes.isEmpty()) {
                writer.write("No clashes found.");
            } else {
                for (String c : clashes) {
                    writer.write(c);
                    writer.newLine();
                }
            }
            writer.close();
            System.out.println("Exported clashes to " + OUTPUT_DIR + "clashes.txt");

        } catch (Exception e) {
            System.out.println("Export failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void displayTimetables(Scanner scanner) {
        if (currentTimetable == null) {
            System.out.println("No timetable generated yet.");
            return;
        }

        System.out.println("\n--- Display Timetables ---");
        System.out.println("1. Overall Timetable");
        System.out.println("2. Faculty Timetable");
        System.out.println("3. Student Timetable");
        System.out.print("Enter choice: ");
        String choice = scanner.nextLine();

        List<com.timetable.models.TimetableEntry> entries = currentTimetable.getAllEntries();
        // Sort
        entries.sort((e1, e2) -> {
            int d1 = getDayValue(e1.getSlot().getDay());
            int d2 = getDayValue(e2.getSlot().getDay());
            if (d1 != d2) return d1 - d2;
            return getTimeValue(e1.getSlot().getTime()) - getTimeValue(e2.getSlot().getTime());
        });

        switch (choice) {
            case "1":
                System.out.println("\n--- Overall Timetable ---");
                // Full Format
                System.out.println(String.format("%-15s %-6s %-10s %-25s %-15s %-10s", 
                    "Slot", "Room", "CourseID", "CourseName", "Faculty", "StudentGroup"));
                for (com.timetable.models.TimetableEntry e : entries) {
                     if (e instanceof com.timetable.models.CourseTimetableEntry) {
                        com.timetable.models.CourseTimetableEntry cte = (com.timetable.models.CourseTimetableEntry) e;
                        String fName = cte.getCourse().getFaculty() != null ? cte.getCourse().getFaculty().getName() : cte.getCourse().getFacultyId();
                        System.out.println(String.format("%-15s %-6s %-10s %-25s %-15s %-10s",
                            cte.getSlot().getDay() + " " + cte.getSlot().getTime(),
                            cte.getRoom().getId(),
                            cte.getCourse().getId(),
                            cte.getCourse().getName(),
                            fName,
                            cte.getCourse().getStudentGroupId()));
                     }
                }
                break;
            case "2":
                System.out.println("\n--- Faculty Timetable ---");
                // No Faculty Column
                System.out.println(String.format("%-15s %-6s %-10s %-25s %-10s", 
                    "Slot", "Room", "CourseID", "CourseName", "StudentGroup"));

                // User said "faculty timetable", could imply all or specific. I'll dump all organized by Faculty?
                // Or just the list without faculty name (which implies it's for A faculty).
                // "create seperate time table for faculty".
                // I will filter by Faculty if user wants, or just dump "All Faculty Timetables" but that's just the Overall one minus user col?
                // Let's prompt.
                System.out.print("Enter Faculty ID (or 'ALL'): ");
                String fId = scanner.nextLine();
                
                for (com.timetable.models.TimetableEntry e : entries) {
                     if (e instanceof com.timetable.models.CourseTimetableEntry) {
                        com.timetable.models.CourseTimetableEntry cte = (com.timetable.models.CourseTimetableEntry) e;
                        String currentFid = cte.getCourse().getFacultyId();
                        if (fId.equalsIgnoreCase("ALL") || fId.equalsIgnoreCase(currentFid)) {
                            // If ALL, maybe print header? No, just list.
                             System.out.println(String.format("%-15s %-6s %-10s %-25s %-10s",
                                cte.getSlot().getDay() + " " + cte.getSlot().getTime(),
                                cte.getRoom().getId(),
                                cte.getCourse().getId(),
                                cte.getCourse().getName(),
                                cte.getCourse().getStudentGroupId()));
                        }
                     }
                }
                break;
            case "3":
                System.out.println("\n--- Student Timetable ---");
                System.out.println(String.format("%-15s %-6s %-10s %-25s %-10s", 
                    "Slot", "Room", "CourseID", "CourseName", "StudentGroup")); // No Faculty

                System.out.print("Enter Group ID (or 'ALL'): ");
                String gId = scanner.nextLine();
                for (com.timetable.models.TimetableEntry e : entries) {
                     if (e instanceof com.timetable.models.CourseTimetableEntry) {
                        com.timetable.models.CourseTimetableEntry cte = (com.timetable.models.CourseTimetableEntry) e;
                        String currentGid = cte.getCourse().getStudentGroupId();
                        if (gId.equalsIgnoreCase("ALL") || gId.equalsIgnoreCase(currentGid)) {
                             System.out.println(String.format("%-15s %-6s %-10s %-25s %-10s",
                                cte.getSlot().getDay() + " " + cte.getSlot().getTime(),
                                cte.getRoom().getId(),
                                cte.getCourse().getId(),
                                cte.getCourse().getName(),
                                cte.getCourse().getStudentGroupId())); // Kept Group Col for context if ALL
                        }
                     }
                }
                break;
            default:
                System.out.println("Invalid sub-choice.");
        }
    }

    private static int getDayValue(String day) {
        switch (day) {
            case "Mon": return 1;
            case "Tue": return 2;
            case "Wed": return 3;
            case "Thu": return 4;
            case "Fri": return 5;
            case "Sat": return 6;
            case "Sun": return 7;
            default: return 99;
        }
    }

    private static int getTimeValue(String timeRange) {
        try {
            String start = timeRange.split("-")[0];
            String[] parts = start.split(":");
            int hour = Integer.parseInt(parts[0]);
            if (hour < 7) hour += 12;
            return hour * 60 + Integer.parseInt(parts[1]);
        } catch (Exception e) {
            return 9999;
        }
    }
}
