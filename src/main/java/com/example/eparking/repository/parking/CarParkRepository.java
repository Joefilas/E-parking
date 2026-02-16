package com.example.eparking.repository.parking;

import com.example.eparking.domain.enums.CarParkStatus;
import com.example.eparking.domain.parking.CarPark;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CarParkRepository extends JpaRepository<CarPark, Long> {
    List<CarPark> findByOwnerId(Long ownerId);

    // Method to find all car parks with status APPROVED
    List<CarPark> findByStatus(CarParkStatus status);

}
