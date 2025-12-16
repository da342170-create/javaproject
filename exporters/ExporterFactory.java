package com.timetable.exporters;

public class ExporterFactory {
    public static TimetableExporter getExporter(String type) {
        if (type.equalsIgnoreCase("csv")) {
            return new CSVExporter();
        } else if (type.equalsIgnoreCase("txt")) {
            return new TXTExporter();
        }
        throw new IllegalArgumentException("Unknown exporter type: " + type);
    }
}
