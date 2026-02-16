package com.example.eparking.service.parking;

import com.example.eparking.domain.enums.CarParkStatus;
import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.domain.user.User;
import com.example.eparking.dto.carpark.UpdateCarParkRequest;
import com.example.eparking.dto.recommendation.RecommendRequest;
import com.example.eparking.dto.reservation.ReservationPreview;
import com.example.eparking.repository.parking.CarParkRepository;
import com.example.eparking.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CarParkServiceTest {

    @Mock
    private CarParkRepository carParkRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReservationService reservationService;

    @InjectMocks
    private CarParkService carParkService;

    private User owner;
    private CarPark carPark;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        owner.setEmail("owner@example.com");

        carPark = new CarPark();
        carPark.setId(100L);
        carPark.setTotalSlots(10);
        carPark.setDisabledSlots(2);
        carPark.setPaypalEmail("payee@example.com");
        carPark.setStatus(CarParkStatus.PENDING);
    }

    @Test
    void addCarPark_shouldAssignOwnerAndInitializeAndSave() {
        when(userRepository.findByEmail(owner.getEmail())).thenReturn(Optional.of(owner));
        when(carParkRepository.save(any(CarPark.class))).thenAnswer(inv -> inv.getArgument(0));

        CarPark result = carParkService.addCarPark(carPark, owner.getEmail());

        assertEquals(owner, result.getOwner());
        assertEquals(10, result.getAvailableSlots());
        assertEquals(2, result.getAvailableDisabledSlots());
        assertEquals(CarParkStatus.PENDING, result.getStatus());
        verify(carParkRepository).save(carPark);
    }

    @Test
    void getOwnerCarParks_shouldReturnListFromRepository() {
        when(carParkRepository.findByOwnerId(1L)).thenReturn(List.of(new CarPark(), new CarPark()));

        List<CarPark> result = carParkService.getOwnerCarParks(1L);

        assertEquals(2, result.size());
        verify(carParkRepository).findByOwnerId(1L);
    }

    @Test
    void getAllApprovedCarParks_shouldReturnOnlyApprovedCarParks() {
        when(carParkRepository.findByStatus(CarParkStatus.APPROVED))
                .thenReturn(List.of(new CarPark(), new CarPark()));

        List<CarPark> result = carParkService.getAllApprovedCarParks();

        assertEquals(2, result.size());
        verify(carParkRepository).findByStatus(CarParkStatus.APPROVED);
    }

    @Test
    void updateCarPark_shouldUpdateSlotsWhenOwnerMatches() {
        UpdateCarParkRequest request = new UpdateCarParkRequest();
        request.setTotalSlots(20);
        request.setDisabledSlots(5);
        request.setRate(3.5);

        carPark.setOwner(owner);

        when(userRepository.findByEmail(owner.getEmail())).thenReturn(Optional.of(owner));
        when(carParkRepository.findById(100L)).thenReturn(Optional.of(carPark));
        when(carParkRepository.save(any(CarPark.class))).thenAnswer(inv -> inv.getArgument(0));

        CarPark result = carParkService.updateCarPark(100L, request, owner.getEmail());

        assertEquals(20, result.getTotalSlots());
        assertEquals(5, result.getDisabledSlots());
        assertEquals(3.5, result.getRate());
    }

    @Test
    void previewReservation_shouldReturnBestMatch() {
        RecommendRequest req = new RecommendRequest();
        req.setDestLat(51.5074);
        req.setDestLng(0.1278);
        req.setMaxRadius(10000);
        req.setHours(2);

        User driver = new User();
        driver.setId(2L);
        driver.setEmail("driver@example.com");

        CarPark cp = new CarPark();
        cp.setId(200L);
        cp.setLatitude(51.5075);
        cp.setLongitude(0.1279);
        cp.setRate(2.0);
        cp.setName("Central Park");
        cp.setAddressLine1("123 Main St");
        cp.setPostcode("E1 6AN");
        cp.setArea("London");
        cp.setStatus(CarParkStatus.APPROVED);

        when(userRepository.findByEmail(driver.getEmail())).thenReturn(Optional.of(driver));
        when(reservationService.userDisabledRatio(driver)).thenReturn(0.1);
        when(carParkRepository.findByStatus(CarParkStatus.APPROVED)).thenReturn(List.of(cp));
        when(reservationService.isAvailable(eq(cp), any(), any())).thenReturn(true);

        ReservationPreview result = carParkService.previewReservation(driver.getEmail(), req);

        assertEquals(cp.getId(), result.getCarParkId());
        assertEquals(cp.getName(), result.getName());
        assertEquals(false, result.isDisabledRequired());
        assertEquals(2, result.getEndTime().getHour() - result.getStartTime().getHour());
    }
}
