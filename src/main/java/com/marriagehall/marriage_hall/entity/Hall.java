package com.marriagehall.marriage_hall.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Catalogue of halls that can be booked. The booking form's dropdown is filled from this table
 * and the rent is looked up from here, so the price is never typed in by hand.
 */
@Entity
@Table(name = "Halls")
public class Hall {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HallID")
    private Integer hallId;

    @Column(name = "HallName", nullable = false, unique = true, length = 100)
    private String hallName;

    @Column(name = "Capacity", nullable = false)
    private Integer capacity;

    @Column(name = "RentAmount", nullable = false, precision = 10, scale = 2)
    private BigDecimal rentAmount;

    public Hall() {
    }

    public Hall(String hallName, Integer capacity, BigDecimal rentAmount) {
        this.hallName = hallName;
        this.capacity = capacity;
        this.rentAmount = rentAmount;
    }

    public Integer getHallId() { return hallId; }
    public void setHallId(Integer hallId) { this.hallId = hallId; }

    public String getHallName() { return hallName; }
    public void setHallName(String hallName) { this.hallName = hallName; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public BigDecimal getRentAmount() { return rentAmount; }
    public void setRentAmount(BigDecimal rentAmount) { this.rentAmount = rentAmount; }
}
