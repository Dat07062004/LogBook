package com.example.eventmanager;

public class Event {
    private final int id;
    private final String name;
    private final String date;
    private final String location;
    private final String organiser;
    private final String type;
    private final String status;

    // Existing Exercise 2 constructor: preserve compatibility before SQLite is connected.
    public Event(String name, String date, String location, String organiser, String type) {
        this(0, name, date, location, organiser, type, "Upcoming");
    }

    // Constructor used when loading and updating events from SQLite.
    public Event(int id, String name, String date, String location,
                 String organiser, String type, String status) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public String getOrganiser() {
        return organiser;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }
}
