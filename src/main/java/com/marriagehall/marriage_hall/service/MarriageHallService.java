package com.marriagehall.marriage_hall.service;

import com.marriagehall.marriage_hall.dto.HallBookingDTO;
import com.marriagehall.marriage_hall.dto.HallDTO;

import java.time.LocalDate;
import java.util.List;

public interface MarriageHallService {

    HallBookingDTO createBooking(HallBookingDTO dto);

    List<HallBookingDTO> getAllBookings();

    HallBookingDTO getBookingById(Integer id);

    HallBookingDTO updateBooking(Integer id, HallBookingDTO dto);

    void cancelBooking(Integer id);

    List<HallBookingDTO> getByDateRange(LocalDate start, LocalDate end);

    List<HallBookingDTO> getByMinCapacity(Integer minCapacity);

    List<HallBookingDTO> getByStatus(String status);

    List<HallDTO> getAllHalls();
}
