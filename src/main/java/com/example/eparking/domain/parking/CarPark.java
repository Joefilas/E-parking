package com.example.eparking.domain.parking;

import com.example.eparking.domain.enums.CarParkStatus;
import com.example.eparking.domain.user.User;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
@Table(name = "car_parks")
public class CarPark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String addressLine1;
    private String postcode;
    private String area;
    private int totalSlots;
    private int disabledSlots;
    private int availableSlots;
    private int availableDisabledSlots;
    private double latitude;
    private double longitude;
    private double rate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CarParkStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    @JsonBackReference // Prevents circular reference
    private User owner;

    @Column(nullable = false)
    private String paypalEmail;

    public CarPark() {
    }

    @Override
    public String toString() {
        return "CarPark{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", addressLine1='" + addressLine1 + '\'' +
                ", postcode='" + postcode + '\'' +
                ", area='" + area + '\'' +
                ", rate=" + rate +
                ", totalSlots=" + totalSlots +
                ", status=" + status +
                '}';
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public int getTotalSlots() {
        return totalSlots;
    }

    public void setTotalSlots(int totalSlots) {
        this.totalSlots = totalSlots;
    }

    public int getDisabledSlots() {
        return disabledSlots;
    }

    public void setDisabledSlots(int disabledSlots) {
        this.disabledSlots = disabledSlots;
    }

    public int getAvailableSlots() {
        return availableSlots;
    }

    public void setAvailableSlots(int availableSlots) {
        this.availableSlots = availableSlots;
    }

    public int getAvailableDisabledSlots() {
        return availableDisabledSlots;
    }

    public void setAvailableDisabledSlots(int availableDisabledSlots) {
        this.availableDisabledSlots = availableDisabledSlots;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public CarParkStatus getStatus() {
        return status;
    }

    public void setStatus(CarParkStatus status) {
        this.status = status;
    }

    public String getPaypalEmail() {
        return paypalEmail;
    }

    public void setPaypalEmail(String paypalEmail) {
        this.paypalEmail = paypalEmail;
    }
}