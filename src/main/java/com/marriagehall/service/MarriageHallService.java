
package com.marriagehall.service;

import java.time.LocalDate;
import java.util.List;

import com.marriagehall.dto.HallBookingDTO;

public interface MarriageHallService {

    HallBookingDTO createBooking(HallBookingDTO booking);

    List<HallBookingDTO> getAllBookings();

    HallBookingDTO getBookingById(Integer id);

    HallBookingDTO updateBooking(Integer id, HallBookingDTO booking);

    void deleteBooking(Integer id);

    List<HallBookingDTO> getBookingsBetweenDates(
            LocalDate startDate, LocalDate endDate);

    List<HallBookingDTO> getBookingsByCapacity(Integer capacity);

    List<HallBookingDTO> getBookingsByStatus(String status);
}
