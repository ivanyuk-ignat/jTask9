package ru.university.ivanyuk.api;

import java.util.List;

public class StepResponse {
    private List<String> events;
    private String state;

    public StepResponse(List<String> events, String state) {
        this.events = events;
        this.state = state;
    }

    public List<String> getEvents() { return events; }
    public void setEvents(List<String> events) { this.events = events; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
}