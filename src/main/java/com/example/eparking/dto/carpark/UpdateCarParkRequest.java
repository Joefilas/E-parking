package com.example.eparking.dto.carpark;

public class UpdateCarParkRequest {
    private Integer totalSlots;
    private Integer disabledSlots;
    private Double rate;

    public Integer getTotalSlots() {
        return totalSlots;
    }

    public void setTotalSlots(Integer totalSlots) {
        this.totalSlots = totalSlots;
    }

    public Integer getDisabledSlots() {
        return disabledSlots;
    }

    public void setDisabledSlots(Integer disabledSlots) {
        this.disabledSlots = disabledSlots;
    }

    public Double getRate() {
        return rate;
    }

    public void setRate(Double rate) {
        this.rate = rate;
    }
}