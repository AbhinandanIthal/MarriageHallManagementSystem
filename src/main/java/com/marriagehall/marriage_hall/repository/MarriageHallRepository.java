package com.marriagehall.marriage_hall.repository;

import com.marriagehall.marriage_hall.entity.MarriageHallBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MarriageHallRepository extends JpaRepository<MarriageHallBooking, Integer> {

    List<MarriageHallBooking> findByEventDateBetween(LocalDate start, LocalDate end);

    List<MarriageHallBooking> findByHallCapacityGreaterThanEqual(Integer capacity);

    List<MarriageHallBooking> findByBookingStatusIgnoreCase(String status);

    /** Used for the double-booking conflict check. */
    List<MarriageHallBooking> findByHallNameIgnoreCaseAndEventDate(String hallName, LocalDate eventDate);
}
