
package com.marriagehall.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.marriagehall.dto.HallBookingDTO;
import com.marriagehall.service.MarriageHallService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/hall-bookings")
public class MarriageHallBookingController {

    private final MarriageHallService service;

    public MarriageHallBookingController(MarriageHallService service) {
        this.service = service;
    }

    // Create booking
    @PostMapping
    public ResponseEntity<HallBookingDTO> createBooking(
            @Valid @RequestBody HallBookingDTO booking) {

        HallBookingDTO saved = service.createBooking(booking);

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // Get all bookings
    @GetMapping
    public ResponseEntity<List<HallBookingDTO>> getAllBookings() {
        return ResponseEntity.ok(service.getAllBookings());
    }

    // Get booking by ID
    @GetMapping("/{id}")
    public ResponseEntity<HallBookingDTO> getBookingById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(service.getBookingById(id));
    }

    // Update booking
    @PutMapping("/{id}")
    public ResponseEntity<HallBookingDTO> updateBooking(
            @PathVariable Integer id,
            @Valid @RequestBody HallBookingDTO booking) {

        return ResponseEntity.ok(service.updateBooking(id, booking));
    }

    // Delete booking
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(
            @PathVariable Integer id) {

        service.deleteBooking(id);

        return ResponseEntity.noContent().build();
    }

    // Report: bookings between dates
    @GetMapping("/reports/dates")
    public ResponseEntity<List<HallBookingDTO>> getBookingsBetweenDates(
            @RequestParam("start") LocalDate startDate,
            @RequestParam("end") LocalDate endDate) {

        return ResponseEntity.ok(
                service.getBookingsBetweenDates(startDate, endDate));
    }

    // Report: bookings by minimum capacity
    @GetMapping("/reports/capacity")
    public ResponseEntity<List<HallBookingDTO>> getBookingsByCapacity(
            @RequestParam("minCapacity") Integer capacity) {

        return ResponseEntity.ok(service.getBookingsByCapacity(capacity));
    }

    // Report: bookings by status
    @GetMapping("/reports/status")
    public ResponseEntity<List<HallBookingDTO>> getBookingsByStatus(
            @RequestParam("status") String status) {

        return ResponseEntity.ok(service.getBookingsByStatus(status));
    }
}
