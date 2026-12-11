package ru.university.ivanyuk.model;

public enum IntersectionType {
    REGULAR(3, 4),
    ROUNDABOUT(3, 6);

    private final int minRoads;
    private final int maxRoads;

    IntersectionType(int minRoads, int maxRoads) {
        this.minRoads = minRoads;
        this.maxRoads = maxRoads;
    }

    public int getMinRoads() { return minRoads; }
    public int getMaxRoads() { return maxRoads; }
}