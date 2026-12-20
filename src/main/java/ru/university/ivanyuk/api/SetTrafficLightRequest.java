package ru.university.ivanyuk.api;

public class SetTrafficLightRequest {
    private int roadIndex;
    private boolean green;

    public int getRoadIndex() { return roadIndex; }
    public void setRoadIndex(int roadIndex) { this.roadIndex = roadIndex; }

    public boolean isGreen() { return green; }
    public void setGreen(boolean green) { this.green = green; }
}