package com.timetable.models;

public abstract class TimetableEntry {
    protected Slot slot;
    protected Room room;

    public TimetableEntry(Slot slot, Room room) {
        this.slot = slot;
        this.room = room;
    }

    public Slot getSlot() { return slot; }
    public Room getRoom() { return room; }

    public abstract String getDetails();
}
