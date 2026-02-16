package com.example.eparking.service.admin;

import com.example.eparking.domain.enums.CarParkStatus;
import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.repository.parking.CarParkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final CarParkRepository carParkRepository;

    @Autowired
    public AdminService(CarParkRepository carParkRepository) {
        this.carParkRepository = carParkRepository;
    }

    public CarPark approveCarPark(Long carParkId) {

        CarPark carPark = carParkRepository.findById(carParkId).get();
        carPark.setStatus(CarParkStatus.APPROVED);

        return carParkRepository.save(carPark);
    }

    public CarPark rejectCarPark(Long carParkId) {

        CarPark carPark = carParkRepository.findById(carParkId).get();
        carPark.setStatus(CarParkStatus.REJECTED);

        return carParkRepository.save(carPark);
    }
}
