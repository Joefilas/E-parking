package com.example.eparking.service.parking;

import com.example.eparking.domain.enums.ReservationStatus;
import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.domain.parking.Reservation;
import com.example.eparking.domain.user.User;
import com.example.eparking.domain.user.Vehicle;
import com.example.eparking.dto.reservation.ReservationRequest;
import com.example.eparking.repository.parking.CarParkRepository;
import com.example.eparking.repository.parking.ReservationRepository;
import com.example.eparking.repository.user.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;



@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final VehicleRepository vehicleRepository;
    private final CarParkRepository carParkRepository;

    @Autowired
    public ReservationService(ReservationRepository reservationRepository, VehicleRepository vehicleRepository, CarParkRepository carParkRepository) {
        this.reservationRepository = reservationRepository;
        this.vehicleRepository = vehicleRepository;
        this.carParkRepository = carParkRepository;
    }

    // Finding confirmed bookies that have gone past end date
    public List<Reservation> findConfirmedBefore(LocalDateTime time) {
        return reservationRepository.findByStatusAndEndTimeBefore(
                ReservationStatus.CONFIRMED, time
        );
    }

    // Update Reservation Status
    public Reservation updateStatus(Long reservationId, ReservationStatus newStatus) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        ReservationStatus oldStatus = reservation.getStatus();
        CarPark carpark = reservation.getCarPark();

        // Decrement availableSLots if status changes to confirmed
        if (oldStatus != ReservationStatus.CONFIRMED && newStatus == ReservationStatus.CONFIRMED) {
            if(reservation.isDisabled()){
                carpark.setAvailableDisabledSlots(carpark.getAvailableDisabledSlots() - 1);
            }else{
                carpark.setAvailableSlots(carpark.getAvailableSlots() - 1);
            }
        }

        // Increment availableSlots if status changes to completed or cancelled
        if (oldStatus == ReservationStatus.CONFIRMED && (newStatus == ReservationStatus.COMPLETED || newStatus == ReservationStatus.CANCELLED)) {
            if(reservation.isDisabled()){
                carpark.setAvailableDisabledSlots(carpark.getAvailableDisabledSlots() + 1);
            }else{
                carpark.setAvailableSlots(carpark.getAvailableSlots() + 1);
            }
        }

        // Persist the car park changes first
        carParkRepository.save(carpark);

        // Then update reservation status
        reservation.setStatus(newStatus);
        return reservationRepository.save(reservation);
    }

    // counts existing CONFIRMED overlaps and checks if slots available
    public boolean isAvailable(CarPark carpark, LocalDateTime start, LocalDateTime end) {
        int taken = reservationRepository.countByCarParkAndStatusAndTimeOverlap(
                carpark, start, end);
        return taken < carpark.getTotalSlots();
    }
    // counts existing CONFIRMED DISBALED overlaps and checks if slots available
    public boolean isDisabledAvailable(CarPark carPark, LocalDateTime start, LocalDateTime end) {
        int taken = reservationRepository
                .countByCarParkAndStatusAndDisabledAndTimeOverlap(carPark, start, end);
        return taken < carPark.getDisabledSlots();
    }

    // User’s historic disabled-spot ratio.
    public double userDisabledRatio(User driver) {
        long disabledReservations = reservationRepository.countByUserAndStatusAndDisabledOnly(driver);
        long totalReservations = reservationRepository.countByUserAndStatus(driver);
        return totalReservations == 0 ? 0.0 : ((double)disabledReservations / totalReservations);
    }

    // Book a new reservation (checks availability)
    public Reservation book(ReservationRequest request, User driver) {

        CarPark carPark = carParkRepository.findById(request.getCarParkId())
                .orElseThrow(() -> new RuntimeException("Car park not found"));

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        LocalDateTime start = request.getStartTime();
        LocalDateTime end   = start.plusHours(request.getHours());

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime maxBooking = now.plusDays(7);

        boolean isDisabled = request.isDisabled();


        if (start.isBefore(now)) {
            throw new IllegalArgumentException("Start time must be in the future");
        }
        if (start.isAfter(maxBooking)) {
            throw new IllegalArgumentException("Start time must be within the next 7 days");
        }


        if (isDisabled) {
            if (!isDisabledAvailable(carPark, start, end)) {
                throw new RuntimeException("No disabled slots available");
            }
        } else {
            if (!isAvailable(carPark, start, end)) {
                throw new RuntimeException("No regular slots available");
            }
        }

        // Create & save
        Reservation reservation = new Reservation(
                driver,
                carPark,
                start,
                end,
                vehicle,
                ReservationStatus.PENDING,
                isDisabled
        );

        reservationRepository.save(reservation);

        //Update status to CONFIRMED
        return updateStatus(reservation.getId(), ReservationStatus.CONFIRMED);
    }

    // List all reservations belonging to a user
    public List<Reservation> getDriverReservations(Long driverId) {
        return reservationRepository.findByUserId(driverId);
    }

    // List all reservations belonging to a carpark
    public List<Reservation> getCarParkReservations(Long ownerId, Long carParkId) {
        // Verify the carPark belongs to this owner
        CarPark carPark = carParkRepository.findById(carParkId)
                .orElseThrow(() -> new RuntimeException("Car Park not found"));
        if (!carPark.getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("You do not own this car park");
        }

        return reservationRepository.findByCarParkId(carParkId);
    }

}