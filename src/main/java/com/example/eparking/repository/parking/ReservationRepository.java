package com.example.eparking.repository.parking;

import com.example.eparking.domain.enums.ReservationStatus;
import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.domain.parking.Reservation;
import com.example.eparking.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByCarParkId(Long carParkId);


    // count how many CONFIRMED bookings overlap [start, end)
    @Query("""
      SELECT COUNT(r) 
      FROM Reservation r
      WHERE 
        r.carPark   = :carPark
        AND r.status = 'CONFIRMED'
        AND r.startTime < :end
        AND r.endTime   > :start
    """)
    int countByCarParkAndStatusAndTimeOverlap(
            @Param("carPark") CarPark cp,
            @Param("start")   LocalDateTime start,
            @Param("end")     LocalDateTime end
    );

    // count how many CONFIRMED DISABLED bookings overlap [start,end]
    @Query("""
      SELECT COUNT(r)
      FROM Reservation r
      WHERE
        r.carPark   = :carPark
        AND r.status = 'CONFIRMED'
        AND r.disabled = true
        AND r.startTime < :end
        AND r.endTime   > :start
    """)
    int countByCarParkAndStatusAndDisabledAndTimeOverlap(
            @Param("carPark") CarPark cp,
            @Param("start")   LocalDateTime start,
            @Param("end")     LocalDateTime end
    );


    // find all reservations still CONFIRMED whose endTime is before 'now'
    List<Reservation> findByStatusAndEndTimeBefore(
            ReservationStatus status,
            LocalDateTime time
    );

    // count how many CONFIRMED reservations THIS user has taken in disabled-only spots
    @Query("""
      SELECT COUNT(r)
      FROM Reservation r
      WHERE r.user    = :user
        AND r.status     = 'CONFIRMED'
        AND r.disabled   = true
    """)
    long countByUserAndStatusAndDisabledOnly(@Param("user") User user);

    // count how many CONFIRMED reservations THIS user has in total
    @Query("""
      SELECT COUNT(r)
      FROM Reservation r
      WHERE r.user    = :user
        AND r.status     = 'CONFIRMED'
    """)
    long countByUserAndStatus(@Param("user") User user);

}
