
package com.marriagehall.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.marriagehall.entity.MarriageHallBooking;

@Repository
public interface MarriageHallBookingRepository
        extends JpaRepository<MarriageHallBooking, Integer> {

    // Check duplicate booking for the same hall and event date
    boolean existsByHallNameAndEventDate(
            String hallName, LocalDate eventDate);

    // Find bookings between two dates
    List<MarriageHallBooking> findByEventDateBetween(
            LocalDate startDate, LocalDate endDate);

    // Find bookings by minimum hall capacity
    List<MarriageHallBooking> findByHallCapacityGreaterThanEqual(
            Integer capacity);

    // Find bookings by status
    List<MarriageHallBooking> findByBookingStatusIgnoreCase(String status);
}
