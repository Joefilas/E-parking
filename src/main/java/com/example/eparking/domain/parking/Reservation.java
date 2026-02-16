package com.example.eparking.domain.parking;

import com.example.eparking.domain.enums.ReservationStatus;
import com.example.eparking.domain.user.User;
import com.example.eparking.domain.user.Vehicle;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    @ManyToOne
    @JoinColumn(name = "driver_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "car_park_id", nullable = false)
    private CarPark carPark;

    @ManyToOne @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    private boolean disabled;

    public Reservation(
            User user,
            CarPark carPark,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Vehicle vehicle,
            ReservationStatus status,
            boolean disabled
    ) {
        this.user = user;
        this.carPark = carPark;
        this.startTime = startTime;
        this.endTime = endTime;
        this.vehicle = vehicle;
        this.status = status;
        this.disabled  = disabled;
    }


    public Reservation() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public CarPark getCarPark() {
        return carPark;
    }

    public void setCarPark(CarPark carPark) {
        this.carPark = carPark;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public boolean isDisabled() {
        return disabled;
    }

    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }
}
