package com.marriagehall.marriage_hall.controller;

import com.marriagehall.marriage_hall.dto.HallDTO;
import com.marriagehall.marriage_hall.service.MarriageHallService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Feeds the hall dropdown (name, capacity, rent) and tells the UI the advance percentage. */
@RestController
@RequestMapping("/api/v1/halls")
public class HallController {

    private final MarriageHallService service;
    private final BigDecimal advancePercent;

    public HallController(MarriageHallService service,
                          @Value("${hall.booking.advance-percent:25}") BigDecimal advancePercent) {
        this.service = service;
        this.advancePercent = advancePercent;
    }

    @GetMapping
    public ResponseEntity<List<HallDTO>> halls() {
        return ResponseEntity.ok(service.getAllHalls());
    }

    @GetMapping("/payment-config")
    public ResponseEntity<Map<String, BigDecimal>> paymentConfig() {
        return ResponseEntity.ok(Map.of("advancePercent", advancePercent));
    }
}
