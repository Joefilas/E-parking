package com.example.eparking.dto.vehicle;

public class VehicleRequest {
    private String registration;
    private String make;
    private String model;

    public VehicleRequest() {}

    public String getRegistration() {
        return registration;
    }
    public void setRegistration(String registration) {
        this.registration = registration;
    }
    public String getMake() {
        return make;
    }
    public void setMake(String make) {
        this.make = make;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }
}