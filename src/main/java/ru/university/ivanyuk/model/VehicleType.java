package ru.university.ivanyuk.model;

public enum VehicleType {
    CAR(1, "Л"),
    TRUCK(2, "Г"),
    ROAD_TRAIN(3, "А");

    private final int length;
    private final String code;

    VehicleType(int length, String code) {
        this.length = length;
        this.code = code;
    }

    public int getLength() { return length; }
    public String getCode() { return code; }
}