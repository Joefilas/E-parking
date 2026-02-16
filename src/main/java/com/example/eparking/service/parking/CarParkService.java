package com.example.eparking.service.parking;

import com.example.eparking.domain.enums.CarParkStatus;
import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.domain.user.User;
import com.example.eparking.dto.carpark.UpdateCarParkRequest;
import com.example.eparking.dto.recommendation.RecommendRequest;
import com.example.eparking.dto.reservation.ReservationPreview;
import com.example.eparking.repository.parking.CarParkRepository;
import com.example.eparking.repository.user.UserRepository;
import com.example.eparking.utils.GeoUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.example.eparking.domain.enums.CarParkStatus.APPROVED;


@Service
public class CarParkService {
    private final CarParkRepository carParkRepository;
    private final UserRepository userRepository;
    private final ReservationService reservationService;




    @Autowired
    public CarParkService(CarParkRepository carParkRepository, UserRepository userRepository, ReservationService reservationService) {
        this.carParkRepository = carParkRepository;
        this.userRepository = userRepository;
        this.reservationService = reservationService;
    }

    public List<CarPark> getOwnerCarParks(Long ownerId) {
        return carParkRepository.findByOwnerId(ownerId);
    }

    public List<CarPark> getAllCarParks() {
        return carParkRepository.findAll();
    }

    public List<CarPark> getAllApprovedCarParks() {
        return carParkRepository.findByStatus(APPROVED);
    }

    public CarPark addCarPark(CarPark carPark, String username) {
        User owner = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        carPark.setOwner(owner);

        // Initialise available slots
        carPark.setAvailableSlots(carPark.getTotalSlots());
        carPark.setAvailableDisabledSlots(carPark.getDisabledSlots());

        //Add Car Park to pending for approval
        carPark.setStatus(CarParkStatus.PENDING);

        // Set payee PayPal address
        carPark.setPaypalEmail(carPark.getPaypalEmail());

        return carParkRepository.save(carPark);
    }

    public CarPark updateCarPark(Long carParkId, UpdateCarParkRequest request, String email) {
        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        CarPark carpark = carParkRepository.findById(carParkId)
                .orElseThrow(() -> new RuntimeException("CarPark not found"));

        // Check authenticated user car park
        if (!carpark.getOwner().getId().equals(owner.getId())){
            throw new RuntimeException("You do not own this car park");
        }

        if (request.getTotalSlots() != null) {
            carpark.setTotalSlots(request.getTotalSlots());
        }
        if (request.getDisabledSlots() != null) {
            carpark.setDisabledSlots(request.getDisabledSlots());
        }
        if (request.getRate() != null) {
            carpark.setRate(request.getRate());
        }

        return carParkRepository.save(carpark);
    }

    public ReservationPreview previewReservation(String email, RecommendRequest req) {
        // 1) Determine if a disabled spot is required
        User driver = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean disabledReq = reservationService.userDisabledRatio(driver) > 0.5;

        // 2) Round “now” up to the next 15-minute mark
        LocalDateTime now = LocalDateTime.now();
        long mins = now.getMinute();
        long nextQuarterMin = ((mins + 14) / 15) * 15;
        LocalDateTime start = now
                .withMinute(0)
                .plusMinutes(nextQuarterMin)
                .withSecond(0)
                .withNano(0);
        LocalDateTime end = start.plusHours(req.getHours());

        // 3) Load approved car parks
        List<CarPark> all = carParkRepository.findByStatus(APPROVED);

        // 4) Filter by radius + availability
        double destLat = req.getDestLat();
        double destLng = req.getDestLng();
        int maxRadius = req.getMaxRadius();

        List<CarPark> candidates = new ArrayList<>();
        for (CarPark cp : all) {
            double dist = GeoUtils.haversine(destLat, destLng, cp.getLatitude(), cp.getLongitude()) * 1000;
            if (dist > maxRadius) {
                continue;
            }
            boolean available = disabledReq
                    ? reservationService.isDisabledAvailable(cp, start, end)
                    : reservationService.isAvailable(cp, start, end);
            if (available) {
                candidates.add(cp);
            }
        }

        if (candidates.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No suitable car parks found within " + (maxRadius / 1000) + " km"
            );
        }

        // 5) Compute maxCost across candidates
        double maxCost = 1.0;
        for (CarPark cp : candidates) {
            double cost = cp.getRate() * req.getHours();
            if (cost > maxCost) {
                maxCost = cost;
            }
        }

        // 6) Score & pick the best car park
        CarPark best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (CarPark cp : candidates) {
            double dist = GeoUtils.haversine(destLat, destLng, cp.getLatitude(), cp.getLongitude()) * 1000;
            double normDist = 1.0 - (dist / maxRadius);

            double cost = cp.getRate() * req.getHours();
            double normCost = 1.0 - (cost / maxCost);

            double score = 0.5 * normDist + 0.5 * normCost;
            if (score > bestScore) {
                bestScore = score;
                best = cp;
            }
        }

        // 7) Build the DTO
        ReservationPreview dto = new ReservationPreview();
        dto.setCarParkId(best.getId());
        dto.setName(best.getName());
        dto.setAddressLine1(best.getAddressLine1());
        dto.setPostcode(best.getPostcode());
        dto.setArea(best.getArea());
        dto.setLatitude(best.getLatitude());
        dto.setLongitude(best.getLongitude());
        dto.setRate(best.getRate());
        dto.setStartTime(start);
        dto.setEndTime(end);
        dto.setDisabledRequired(disabledReq);

        return dto;
    }
}
