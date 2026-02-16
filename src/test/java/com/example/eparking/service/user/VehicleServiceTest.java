package com.example.eparking.service.user;

import com.example.eparking.domain.user.User;
import com.example.eparking.domain.user.Vehicle;
import com.example.eparking.dto.vehicle.VehicleRequest;
import com.example.eparking.repository.user.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleService vehicleService;

    private User user;
    private VehicleRequest request;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        request = new VehicleRequest();
        request.setRegistration("ABC123");
        request.setMake("Renault");
        request.setModel("Scenic");
    }

    @Test
    void getDriverVehicles_shouldReturnListOfVehicles() {
        when(vehicleRepository.findByUserId(1L)).thenReturn(List.of(new Vehicle(), new Vehicle()));

        List<Vehicle> result = vehicleService.getDriverVehicles(1L);

        assertEquals(2, result.size());
        verify(vehicleRepository).findByUserId(1L);
    }

    @Test
    void addVehicle_shouldCreateAndSaveVehicle() {
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));

        Vehicle result = vehicleService.addVehicle(request, user);

        assertEquals("ABC123", result.getRegistration());
        assertEquals("Renault", result.getMake());
        assertEquals("Scenic", result.getModel());
        assertEquals(user, result.getUser());
        verify(vehicleRepository).save(any(Vehicle.class));
    }
}
