package ru.university.ivanyuk.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Road {
    private final UUID id;
    private final String name;
    private final int lanes;
    private final int length;
    private final Vehicle[][] cells;
    private final List<Vehicle> vehicles = new ArrayList<>();
    private TrafficLight trafficLight;
    private SignType signType;

    public Road(UUID id, String name, int lanes, int length, TrafficLight trafficLight, SignType signType) {
        this.id = id;
        this.name = name;
        this.lanes = lanes;
        this.length = length;
        this.cells = new Vehicle[lanes][length];
        this.trafficLight = trafficLight;
        this.signType = signType;
    }

    public boolean isRangeFree(int lane, int headPos, int len, Vehicle ignore) {
        if (lane < 0 || lane >= lanes || headPos >= length || headPos - len + 1 < 0) {
            return false;
        }
        for (int p = headPos - len + 1; p <= headPos; p++) {
            if (cells[lane][p] != null && cells[lane][p] != ignore) {
                return false;
            }
        }
        return true;
    }

    public void place(Vehicle v) {
        for (int p = v.getHeadPos() - v.getType().getLength() + 1; p <= v.getHeadPos(); p++) {
            cells[v.getLane()][p] = v;
        }
    }

    public void clear(Vehicle v) {
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                if (cells[l][p] == v) cells[l][p] = null;
            }
        }
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public int getLanes() { return lanes; }
    public int getLength() { return length; }
    public Vehicle[][] getCells() { return cells; }
    public List<Vehicle> getVehicles() { return vehicles; }
    public TrafficLight getTrafficLight() { return trafficLight; }
    public void setTrafficLight(TrafficLight trafficLight) { this.trafficLight = trafficLight; }
    public SignType getSignType() { return signType; }
    public void setSignType(SignType signType) { this.signType = signType; }
}