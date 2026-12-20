package ru.university.ivanyuk.api;

import ru.university.ivanyuk.model.IntersectionType;

public class CreateIntersectionRequest {
    private String name;
    private IntersectionType type;
    private int roadCount;
    private int lanes;
    private int length;
    private boolean withLights;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public IntersectionType getType() { return type; }
    public void setType(IntersectionType type) { this.type = type; }

    public int getRoadCount() { return roadCount; }
    public void setRoadCount(int roadCount) { this.roadCount = roadCount; }

    public int getLanes() { return lanes; }
    public void setLanes(int lanes) { this.lanes = lanes; }

    public int getLength() { return length; }
    public void setLength(int length) { this.length = length; }

    public boolean isWithLights() { return withLights; }
    public void setWithLights(boolean withLights) { this.withLights = withLights; }
}