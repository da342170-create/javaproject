package com.timetable.models;

import java.util.Objects;

public class Slot {
    private String day;
    private String time; // e.g., "10:00-11:00"

    public Slot(String day, String time) {
        this.day = day;
        this.time = time;
    }

    public String getDay() { return day; }
    public String getTime() { return time; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Slot slot = (Slot) o;
        return Objects.equals(day, slot.day) && Objects.equals(time, slot.time);
    }

    @Override
    public int hashCode() {
        return Objects.hash(day, time);
    }

    @Override
    public String toString() {
        return day + " " + time;
    }
}
