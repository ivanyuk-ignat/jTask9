package ru.university.ivanyuk.api;

import ru.university.ivanyuk.model.Maneuver;
import ru.university.ivanyuk.model.VehicleType;

public class AddVehicleRequest {
    private int roadIndex;
    private int lane;
    private VehicleType type;
    private Maneuver maneuver;

    public int getRoadIndex() { return roadIndex; }
    public void setRoadIndex(int roadIndex) { this.roadIndex = roadIndex; }

    public int getLane() { return lane; }
    public void setLane(int lane) { this.lane = lane; }

    public VehicleType getType() { return type; }
    public void setType(VehicleType type) { this.type = type; }

    public Maneuver getManeuver() { return maneuver; }
    public void setManeuver(Maneuver maneuver) { this.maneuver = maneuver; }
}