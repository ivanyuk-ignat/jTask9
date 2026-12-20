package ru.university.ivanyuk.api;

import ru.university.ivanyuk.model.SignType;

public class SetSignRequest {
    private int roadIndex;
    private SignType signType;

    public int getRoadIndex() { return roadIndex; }
    public void setRoadIndex(int roadIndex) { this.roadIndex = roadIndex; }

    public SignType getSignType() { return signType; }
    public void setSignType(SignType signType) { this.signType = signType; }
}