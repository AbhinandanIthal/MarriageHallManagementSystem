
package com.marriagehall.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.marriagehall.dto.HallBookingDTO;
import com.marriagehall.entity.MarriageHallBooking;
import com.marriagehall.exception.ResourceNotFoundException;
import com.marriagehall.repository.MarriageHallBookingRepository;

@Service
public class MarriageHallBookingService implements MarriageHallService {

    private final MarriageHallBookingRepository repository;

    public MarriageHallBookingService(
            MarriageHallBookingRepository repository) {
        this.repository = repository;
    }

    // Convert Entity to DTO
    private HallBookingDTO convertToDTO(MarriageHallBooking booking) {

        HallBookingDTO dto = new HallBookingDTO();

        dto.setBookingId(booking.getBookingId());
        dto.setCustomerName(booking.getCustomerName());
        dto.setHallName(booking.getHallName());
        dto.setEventDate(booking.getEventDate());
        dto.setHallCapacity(booking.getHallCapacity());
        dto.setRentAmount(booking.getRentAmount());
        dto.setBookingStatus(booking.getBookingStatus());

        return dto;
    }

    // Convert DTO to Entity
    private MarriageHallBooking convertToEntity(HallBookingDTO dto) {

        MarriageHallBooking booking = new MarriageHallBooking();

        booking.setCustomerName(dto.getCustomerName());
        booking.setHallName(dto.getHallName());
        booking.setEventDate(dto.getEventDate());
        booking.setHallCapacity(dto.getHallCapacity());
        booking.setRentAmount(dto.getRentAmount());
        booking.setBookingStatus(dto.getBookingStatus());

        return booking;
    }

    // Create a new booking
    @Override
    public HallBookingDTO createBooking(HallBookingDTO dto) {

        boolean exists = repository.existsByHallNameAndEventDate(
                dto.getHallName(), dto.getEventDate());

        if (exists) {
            throw new RuntimeException(
                    "This hall is already booked on the selected date");
        }

        if (dto.getBookingStatus() == null
                || dto.getBookingStatus().isBlank()) {
            dto.setBookingStatus("PENDING");
        }

        MarriageHallBooking booking = convertToEntity(dto);

        MarriageHallBooking saved = repository.save(booking);

        return convertToDTO(saved);
    }

    // Get all bookings
    @Override
    public List<HallBookingDTO> getAllBookings() {

        return repository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get booking by ID
    @Override
    public HallBookingDTO getBookingById(Integer id) {

        MarriageHallBooking booking = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with ID: " + id));

        return convertToDTO(booking);
    }

    // Update booking
    @Override
    public HallBookingDTO updateBooking(
            Integer id, HallBookingDTO dto) {

        MarriageHallBooking existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with ID: " + id));

        boolean duplicate = repository.existsByHallNameAndEventDate(
                dto.getHallName(), dto.getEventDate());

        boolean sameBooking = existing.getHallName().equalsIgnoreCase(
                dto.getHallName())
                && existing.getEventDate().equals(dto.getEventDate());

        if (duplicate && !sameBooking) {
            throw new RuntimeException(
                    "This hall is already booked on the selected date");
        }

        existing.setCustomerName(dto.getCustomerName());
        existing.setHallName(dto.getHallName());
        existing.setEventDate(dto.getEventDate());
        existing.setHallCapacity(dto.getHallCapacity());
        existing.setRentAmount(dto.getRentAmount());
        existing.setBookingStatus(dto.getBookingStatus());

        MarriageHallBooking updated = repository.save(existing);

        return convertToDTO(updated);
    }

    // Delete booking
    @Override
    public void deleteBooking(Integer id) {

        MarriageHallBooking booking = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with ID: " + id));

        repository.delete(booking);
    }

    // Report: bookings between dates
    @Override
    public List<HallBookingDTO> getBookingsBetweenDates(
            LocalDate startDate, LocalDate endDate) {

        return repository.findByEventDateBetween(startDate, endDate)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Report: bookings by minimum capacity
    @Override
    public List<HallBookingDTO> getBookingsByCapacity(Integer capacity) {

        return repository.findByHallCapacityGreaterThanEqual(capacity)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Report: bookings by status
    @Override
    public List<HallBookingDTO> getBookingsByStatus(String status) {

        return repository.findByBookingStatusIgnoreCase(status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}
