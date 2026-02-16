package com.example.eparking.service.admin;

import com.example.eparking.domain.enums.CarParkStatus;
import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.repository.parking.CarParkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private CarParkRepository carParkRepository;

    @InjectMocks
    private AdminService adminService;

    private CarPark carPark;

    @BeforeEach
    void setUp() {
        carPark = new CarPark();
        carPark.setId(1L);
        carPark.setStatus(CarParkStatus.PENDING);
    }

    @Test
    void approveCarPark_shouldSetStatusToApprovedAndSave() {
        when(carParkRepository.findById(1L)).thenReturn(Optional.of(carPark));
        when(carParkRepository.save(any(CarPark.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CarPark result = adminService.approveCarPark(1L);

        assertEquals(CarParkStatus.APPROVED, result.getStatus());
        verify(carParkRepository).save(carPark);
    }

    @Test
    void rejectCarPark_shouldSetStatusToRejectedAndSave() {
        when(carParkRepository.findById(1L)).thenReturn(Optional.of(carPark));
        when(carParkRepository.save(any(CarPark.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CarPark result = adminService.rejectCarPark(1L);

        assertEquals(CarParkStatus.REJECTED, result.getStatus());
        verify(carParkRepository).save(carPark);
    }

    @Test
    void approveCarPark_shouldThrowExceptionWhenNotFound() {
        when(carParkRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> adminService.approveCarPark(1L));
    }

    @Test
    void rejectCarPark_shouldThrowExceptionWhenNotFound() {
        when(carParkRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> adminService.rejectCarPark(1L));
    }
}
