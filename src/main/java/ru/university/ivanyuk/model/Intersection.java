package ru.university.ivanyuk.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Intersection {
    private final UUID id;
    private final String name;
    private final IntersectionType type;
    private final List<Road> roads;
    private final int ringLanes;
    private final int ringLength;
    private final Vehicle[][] ringCells;
    private final List<Vehicle> ringVehicles = new ArrayList<>();
    private int stepCount;
    private int seq = 1;

    public Intersection(UUID id, String name, IntersectionType type, List<Road> roads, int ringLanes) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.roads = roads;
        this.ringLanes = ringLanes;
        this.ringLength = type == IntersectionType.ROUNDABOUT ? roads.size() * 4 : 0;
        this.ringCells = type == IntersectionType.ROUNDABOUT ? new Vehicle[ringLanes][ringLength] : new Vehicle[0][0];
    }

    public boolean isRingFree(int lane, int headPos, int len, Vehicle ignore) {
        if (type != IntersectionType.ROUNDABOUT || lane < 0 || lane >= ringLanes) {
            return false;
        }
        for (int i = 0; i < len; i++) {
            int pos = Math.floorMod(headPos - i, ringLength);
            if (ringCells[lane][pos] != null && ringCells[lane][pos] != ignore) {
                return false;
            }
        }
        return true;
    }

    public void placeOnRing(Vehicle v) {
        for (int i = 0; i < v.getType().getLength(); i++) {
            int pos = Math.floorMod(v.getHeadPos() - i, ringLength);
            ringCells[v.getLane()][pos] = v;
        }
    }

    public void clearRing(Vehicle v) {
        for (int l = 0; l < ringLanes; l++) {
            for (int p = 0; p < ringLength; p++) {
                if (ringCells[l][p] == v) ringCells[l][p] = null;
            }
        }
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public IntersectionType getType() { return type; }
    public List<Road> getRoads() { return roads; }
    public int getRingLanes() { return ringLanes; }
    public int getRingLength() { return ringLength; }
    public Vehicle[][] getRingCells() { return ringCells; }
    public List<Vehicle> getRingVehicles() { return ringVehicles; }
    public int getStepCount() { return stepCount; }
    public void nextStep() { stepCount++; }
    public int nextVehicleSeq() { return seq++; }
    public void setStepCount(int stepCount) { this.stepCount = stepCount; }
    public int getSeq() { return seq; }
    public void setSeq(int seq) { this.seq = seq; }
}