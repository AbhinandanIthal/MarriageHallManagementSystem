
package com.marriagehall.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "MarriageHallBookings")
public class MarriageHallBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BookingID")
    private Integer bookingId;

    @NotBlank(message = "Customer name is required")
    @Column(name = "CustomerName", nullable = false)
    private String customerName;

    @NotBlank(message = "Hall name is required")
    @Column(name = "HallName", nullable = false)
    private String hallName;

    @Future(message = "Event date must be in the future")
    @Column(name = "EventDate", nullable = false)
    private LocalDate eventDate;

    @Min(value = 51, message = "Hall capacity must be greater than 50")
    @Column(name = "HallCapacity", nullable = false)
    private Integer hallCapacity;

    @DecimalMin(value = "0.01", message = "Rent must be greater than zero")
    @Column(name = "RentAmount", nullable = false)
    private BigDecimal rentAmount;

    @Pattern(
        regexp = "CONFIRMED|PENDING|CANCELLED",
        message = "Invalid booking status"
    )
    @Column(name = "BookingStatus", nullable = false)
    private String bookingStatus;

    // Default constructor
    public MarriageHallBooking() {
    }

    // Getters and Setters

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getHallName() {
        return hallName;
    }

    public void setHallName(String hallName) {
        this.hallName = hallName;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public Integer getHallCapacity() {
        return hallCapacity;
    }

    public void setHallCapacity(Integer hallCapacity) {
        this.hallCapacity = hallCapacity;
    }

    public BigDecimal getRentAmount() {
        return rentAmount;
    }

    public void setRentAmount(BigDecimal rentAmount) {
        this.rentAmount = rentAmount;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }
}
