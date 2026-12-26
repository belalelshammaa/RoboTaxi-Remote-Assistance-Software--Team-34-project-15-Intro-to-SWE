package com.autonomyegypt.ras.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Vehicle {
    private final String vehicleId;
    private final String model;
    private VehicleStatus status;
    private double odometerKm;
    private final List<String> cameraFeeds;

    public Vehicle(String vehicleId,
                   String model,
                   VehicleStatus status,
                   double odometerKm,
                   List<String> cameraFeeds) {
        this.vehicleId = vehicleId;
        this.model = model;
        this.status = status;
        this.odometerKm = odometerKm;
        this.cameraFeeds = new ArrayList<>();
        if (cameraFeeds != null) {
            this.cameraFeeds.addAll(cameraFeeds);
        }
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getModel() {
        return model;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    public double getOdometerKm() {
        return odometerKm;
    }

    public void setOdometerKm(double odometerKm) {
        this.odometerKm = odometerKm;
    }

    public List<String> getCameraFeeds() {
        return Collections.unmodifiableList(cameraFeeds);
    }
}
