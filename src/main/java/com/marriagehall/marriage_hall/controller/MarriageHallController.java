package com.marriagehall.marriage_hall.controller;

import com.marriagehall.marriage_hall.dto.HallBookingDTO;
import com.marriagehall.marriage_hall.service.MarriageHallService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Layer 1 (Presentation) - /api/v1/hall-bookings. */
@RestController
@RequestMapping("/api/v1/hall-bookings")
public class MarriageHallController {

    private final MarriageHallService service;

    public MarriageHallController(MarriageHallService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<HallBookingDTO> add(@Valid @RequestBody HallBookingDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createBooking(dto));
    }

    @GetMapping
    public ResponseEntity<List<HallBookingDTO>> display() {
        return ResponseEntity.ok(service.getAllBookings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HallBookingDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getBookingById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HallBookingDTO> update(@PathVariable Integer id, @Valid @RequestBody HallBookingDTO dto) {
        return ResponseEntity.ok(service.updateBooking(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Integer id) {
        service.cancelBooking(id);
        return ResponseEntity.noContent().build();
    }

    // ---- reports ----

    @GetMapping("/reports/dates")
    public ResponseEntity<List<HallBookingDTO>> byDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(service.getByDateRange(start, end));
    }

    @GetMapping("/reports/capacity")
    public ResponseEntity<List<HallBookingDTO>> byCapacity(@RequestParam Integer minCapacity) {
        return ResponseEntity.ok(service.getByMinCapacity(minCapacity));
    }

    @GetMapping("/reports/status")
    public ResponseEntity<List<HallBookingDTO>> byStatus(@RequestParam String status) {
        return ResponseEntity.ok(service.getByStatus(status));
    }
}
