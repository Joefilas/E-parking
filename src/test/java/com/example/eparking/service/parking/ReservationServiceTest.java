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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private CarParkRepository carParkRepository;

    @InjectMocks
    private ReservationService reservationService;

    private CarPark carPark;
    private User user;
    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        vehicle = new Vehicle();
        vehicle.setId(1L);

        carPark = new CarPark();
        carPark.setId(1L);
        carPark.setTotalSlots(10);
        carPark.setDisabledSlots(2);
        carPark.setAvailableSlots(10);
        carPark.setAvailableDisabledSlots(2);
    }

    @Test
    void isAvailable_shouldReturnTrueWhenSlotsAvailable() {
        when(reservationRepository.countByCarParkAndStatusAndTimeOverlap(eq(carPark), any(), any())).thenReturn(5);

        boolean available = reservationService.isAvailable(carPark, LocalDateTime.now(), LocalDateTime.now().plusHours(1));

        assertTrue(available);
    }

    @Test
    void isDisabledAvailable_shouldReturnFalseWhenTooManyOverlaps() {
        when(reservationRepository.countByCarParkAndStatusAndDisabledAndTimeOverlap(eq(carPark), any(), any())).thenReturn(3);

        boolean result = reservationService.isDisabledAvailable(carPark, LocalDateTime.now(), LocalDateTime.now().plusHours(1));

        assertFalse(result);
    }

    @Test
    void userDisabledRatio_shouldReturnCorrectRatio() {
        when(reservationRepository.countByUserAndStatusAndDisabledOnly(user)).thenReturn(2L);
        when(reservationRepository.countByUserAndStatus(user)).thenReturn(5L);

        double ratio = reservationService.userDisabledRatio(user);

        assertEquals(0.4, ratio, 0.01);
    }

    @Test
    void updateStatus_shouldDecrementAvailableSlotsWhenConfirming() {
        Reservation reservation = new Reservation();
        reservation.setId(10L);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCarPark(carPark);
        reservation.setDisabled(false);

        when(reservationRepository.findById(10L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(carParkRepository.save(any())).thenReturn(carPark);

        Reservation result = reservationService.updateStatus(10L, ReservationStatus.CONFIRMED);

        assertEquals(ReservationStatus.CONFIRMED, result.getStatus());
        assertEquals(9, carPark.getAvailableSlots());
    }

    @Test
    void updateStatus_shouldIncrementDisabledSlotsWhenCancelling() {
        carPark.setAvailableDisabledSlots(1);

        Reservation reservation = new Reservation();
        reservation.setId(20L);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCarPark(carPark);
        reservation.setDisabled(true);

        when(reservationRepository.findById(20L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(carParkRepository.save(any())).thenReturn(carPark);

        Reservation result = reservationService.updateStatus(20L, ReservationStatus.CANCELLED);

        assertEquals(ReservationStatus.CANCELLED, result.getStatus());
        assertEquals(2, carPark.getAvailableDisabledSlots());
    }

    @Test
    void book_shouldCreateAndConfirmReservation() {
        ReservationRequest req = new ReservationRequest();
        req.setCarParkId(1L);
        req.setVehicleId(1L);
        req.setStartTime(LocalDateTime.now().plusHours(1));
        req.setHours(2);
        req.setDisabled(false);

        when(carParkRepository.findById(1L)).thenReturn(Optional.of(carPark));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(reservationRepository.countByCarParkAndStatusAndTimeOverlap(eq(carPark), any(), any())).thenReturn(0);

        Reservation savedReservation = new Reservation();
        savedReservation.setCarPark(carPark);
        savedReservation.setStatus(ReservationStatus.PENDING);
        savedReservation.setDisabled(false);
        savedReservation.setId(99L); // simulate DB-assigned ID

        when(reservationRepository.save(any(Reservation.class)))
                .thenReturn(savedReservation);

        when(reservationRepository.findById(any())).thenReturn(Optional.of(savedReservation));

        Reservation confirmed = new Reservation();
        confirmed.setId(99L);
        confirmed.setStatus(ReservationStatus.CONFIRMED);
        confirmed.setCarPark(carPark);
        confirmed.setDisabled(false);

        when(reservationRepository.save(argThat(r -> r.getStatus() == ReservationStatus.CONFIRMED)))
                .thenReturn(confirmed);

        Reservation result = reservationService.book(req, user);

        assertNotNull(result);
        assertEquals(99L, result.getId());
        assertEquals(ReservationStatus.CONFIRMED, result.getStatus());
    }

    @Test
    void getDriverReservations_shouldReturnUserReservations() {
        when(reservationRepository.findByUserId(1L)).thenReturn(List.of(new Reservation(), new Reservation()));

        List<Reservation> reservations = reservationService.getDriverReservations(1L);

        assertEquals(2, reservations.size());
    }

    @Test
    void getCarParkReservations_shouldReturnReservationsIfOwnerMatches() {
        carPark.setOwner(user);
        when(carParkRepository.findById(1L)).thenReturn(Optional.of(carPark));
        when(reservationRepository.findByCarParkId(1L)).thenReturn(List.of(new Reservation()));

        List<Reservation> result = reservationService.getCarParkReservations(1L, 1L);

        assertEquals(1, result.size());
    }

    @Test
    void getCarParkReservations_shouldThrowIfOwnerDoesNotMatch() {
        User otherUser = new User();
        otherUser.setId(2L);
        carPark.setOwner(otherUser);

        when(carParkRepository.findById(1L)).thenReturn(Optional.of(carPark));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                reservationService.getCarParkReservations(1L, 1L)
        );

        assertEquals("You do not own this car park", ex.getMessage());
    }
}
