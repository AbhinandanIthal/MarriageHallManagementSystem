package com.marriagehall.marriage_hall.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request / response body for /api/v1/hall-bookings.
 * <p>
 * hallCapacity, rentAmount, amountPaid and balanceAmount are calculated on the server from the
 * selected hall and payment type, so any value the client sends for them is ignored.
 */
public class HallBookingDTO {

    private Integer bookingId;

    @NotBlank(message = "Customer name is required")
    @Size(min = 2, max = 100, message = "Customer name must be 2 to 100 characters")
    @Pattern(regexp = "^[\\p{L}][\\p{L} .'\\-]*$", message = "Customer name may contain only letters, spaces, . ' and -")
    private String customerName;

    @NotBlank(message = "Please select a hall")
    private String hallName;

    @NotNull(message = "Event date is required")
    @Future(message = "Event date must be a future date")
    private LocalDate eventDate;

    private Integer hallCapacity;

    private BigDecimal rentAmount;

    @NotBlank(message = "Booking status is required")
    @Pattern(regexp = "(?i)CONFIRMED|PENDING|CANCELLED", message = "Booking status must be CONFIRMED, PENDING or CANCELLED")
    private String bookingStatus;

    @NotBlank(message = "Please choose full payment or advance payment")
    @Pattern(regexp = "(?i)FULL|ADVANCE", message = "Payment type must be FULL or ADVANCE")
    private String paymentType;

    private BigDecimal amountPaid;

    private BigDecimal balanceAmount;

    public HallBookingDTO() {
    }

    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getHallName() { return hallName; }
    public void setHallName(String hallName) { this.hallName = hallName; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public Integer getHallCapacity() { return hallCapacity; }
    public void setHallCapacity(Integer hallCapacity) { this.hallCapacity = hallCapacity; }

    public BigDecimal getRentAmount() { return rentAmount; }
    public void setRentAmount(BigDecimal rentAmount) { this.rentAmount = rentAmount; }

    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }

    public BigDecimal getBalanceAmount() { return balanceAmount; }
    public void setBalanceAmount(BigDecimal balanceAmount) { this.balanceAmount = balanceAmount; }
}
