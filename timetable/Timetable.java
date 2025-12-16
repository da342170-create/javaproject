package com.timetable.timetable;

import com.timetable.models.TimetableEntry;
import com.timetable.models.Slot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Timetable {
    private Map<Slot, List<TimetableEntry>> schedule;

    public Timetable() {
        this.schedule = new HashMap<>();
    }

    public void addEntry(TimetableEntry entry) {
        schedule.computeIfAbsent(entry.getSlot(), k -> new ArrayList<>()).add(entry);
    }

    public List<TimetableEntry> getEntriesAt(Slot slot) {
        return schedule.getOrDefault(slot, new ArrayList<>());
    }

    public Map<Slot, List<TimetableEntry>> getSchedule() {
        return schedule;
    }

    public List<TimetableEntry> getAllEntries() {
        List<TimetableEntry> allEntries = new ArrayList<>();
        for (List<TimetableEntry> entries : schedule.values()) {
            allEntries.addAll(entries);
        }
        return allEntries;
    }
}
