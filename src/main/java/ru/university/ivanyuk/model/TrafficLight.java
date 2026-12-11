package ru.university.ivanyuk.model;

public class TrafficLight {
    private boolean green;
    private int timer;
    private final int duration;

    public TrafficLight(boolean green, int duration) {
        this.green = green;
        this.duration = duration;
    }

    public void tick() {
        timer++;
        if (timer >= duration) {
            green = !green;
            timer = 0;
        }
    }

    public boolean isGreen() { return green; }
    public void setGreen(boolean green) {
        this.green = green;
        this.timer = 0;
    }
}