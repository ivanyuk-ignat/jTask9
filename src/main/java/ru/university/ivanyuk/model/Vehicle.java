package ru.university.ivanyuk.model;

import java.util.UUID;

public class Vehicle {
    private final UUID id;
    private final String label;
    private final VehicleType type;
    private Maneuver maneuver;
    private int lane;
    private int headPos;
    private int targetRoadIndex = -1;

    public Vehicle(UUID id, String label, VehicleType type, Maneuver maneuver, int lane, int headPos) {
        this.id = id;
        this.label = label;
        this.type = type;
        this.maneuver = maneuver;
        this.lane = lane;
        this.headPos = headPos;
    }

    public UUID getId() { return id; }
    public String getLabel() { return label; }
    public VehicleType getType() { return type; }
    public Maneuver getManeuver() { return maneuver; }
    public void setManeuver(Maneuver maneuver) { this.maneuver = maneuver; }
    public int getLane() { return lane; }
    public void setLane(int lane) { this.lane = lane; }
    public int getHeadPos() { return headPos; }
    public void setHeadPos(int headPos) { this.headPos = headPos; }
    public int getTargetRoadIndex() { return targetRoadIndex; }
    public void setTargetRoadIndex(int targetRoadIndex) { this.targetRoadIndex = targetRoadIndex; }
}