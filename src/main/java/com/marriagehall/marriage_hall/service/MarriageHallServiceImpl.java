package com.marriagehall.marriage_hall.service;

import com.marriagehall.marriage_hall.dto.HallBookingDTO;
import com.marriagehall.marriage_hall.dto.HallDTO;
import com.marriagehall.marriage_hall.entity.Hall;
import com.marriagehall.marriage_hall.entity.MarriageHallBooking;
import com.marriagehall.marriage_hall.exception.BookingConflictException;
import com.marriagehall.marriage_hall.exception.InvalidBookingException;
import com.marriagehall.marriage_hall.exception.ResourceNotFoundException;
import com.marriagehall.marriage_hall.repository.HallRepository;
import com.marriagehall.marriage_hall.repository.MarriageHallRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Layer 2 (Business logic).
 * <ul>
 *   <li>Looks the hall up in the catalogue and takes capacity and rent from it (price is automatic).</li>
 *   <li>Validates: future event date, capacity &gt; 50, rent &gt; 0.</li>
 *   <li>Checks for a double booking of the same hall on the same date.</li>
 *   <li>Calculates AmountPaid / BalanceAmount for FULL or ADVANCE payment.</li>
 * </ul>
 */
@Service
@Transactional
public class MarriageHallServiceImpl implements MarriageHallService {

    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String PAYMENT_FULL = "FULL";
    public static final String PAYMENT_ADVANCE = "ADVANCE";
    public static final int MIN_CAPACITY_EXCLUSIVE = 50;

    private final MarriageHallRepository bookingRepository;
    private final HallRepository hallRepository;
    private final BigDecimal advancePercent;

    public MarriageHallServiceImpl(MarriageHallRepository bookingRepository,
                                   HallRepository hallRepository,
                                   @Value("${hall.booking.advance-percent:25}") BigDecimal advancePercent) {
        this.bookingRepository = bookingRepository;
        this.hallRepository = hallRepository;
        this.advancePercent = advancePercent;
    }

    // ---------------------------------------------------------------- CRUD

    @Override
    public HallBookingDTO createBooking(HallBookingDTO dto) {
        MarriageHallBooking booking = new MarriageHallBooking();
        applyAndValidate(booking, dto, null);
        return toDto(bookingRepository.save(booking));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HallBookingDTO> getAllBookings() {
        return bookingRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HallBookingDTO getBookingById(Integer id) {
        return toDto(findOrThrow(id));
    }

    @Override
    public HallBookingDTO updateBooking(Integer id, HallBookingDTO dto) {
        MarriageHallBooking booking = findOrThrow(id);
        applyAndValidate(booking, dto, id);
        return toDto(bookingRepository.save(booking));
    }

    @Override
    public void cancelBooking(Integer id) {
        bookingRepository.delete(findOrThrow(id));
    }

    // ------------------------------------------------------------- Reports

    @Override
    @Transactional(readOnly = true)
    public List<HallBookingDTO> getByDateRange(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new InvalidBookingException("Both start and end dates are required");
        }
        if (start.isAfter(end)) {
            throw new InvalidBookingException("Start date must not be after end date");
        }
        return bookingRepository.findByEventDateBetween(start, end).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HallBookingDTO> getByMinCapacity(Integer minCapacity) {
        if (minCapacity == null || minCapacity < 0) {
            throw new InvalidBookingException("Minimum capacity must be zero or more");
        }
        return bookingRepository.findByHallCapacityGreaterThanEqual(minCapacity).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HallBookingDTO> getByStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new InvalidBookingException("Status is required");
        }
        return bookingRepository.findByBookingStatusIgnoreCase(status.trim()).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HallDTO> getAllHalls() {
        return hallRepository.findAllByOrderByHallNameAsc().stream()
                .map(h -> new HallDTO(h.getHallId(), h.getHallName(), h.getCapacity(), h.getRentAmount()))
                .toList();
    }

    // ------------------------------------------------------------- Helpers

    private MarriageHallBooking findOrThrow(Integer id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + id));
    }

    /** Validates the DTO against the business rules and copies the result into the entity. */
    private void applyAndValidate(MarriageHallBooking booking, HallBookingDTO dto, Integer excludeId) {
        if (dto.getCustomerName() == null || dto.getCustomerName().isBlank()) {
            throw new InvalidBookingException("Customer name is required");
        }
        if (dto.getEventDate() == null || !dto.getEventDate().isAfter(LocalDate.now())) {
            throw new InvalidBookingException("Event date must be a future date");
        }

        // Capacity and rent always come from the catalogue, never from the client.
        Hall hall = hallRepository.findByHallNameIgnoreCase(dto.getHallName() == null ? "" : dto.getHallName().trim())
                .orElseThrow(() -> new InvalidBookingException("Selected hall does not exist: " + dto.getHallName()));
        if (hall.getCapacity() == null || hall.getCapacity() <= MIN_CAPACITY_EXCLUSIVE) {
            throw new InvalidBookingException("Hall capacity must be greater than " + MIN_CAPACITY_EXCLUSIVE);
        }
        if (hall.getRentAmount() == null || hall.getRentAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidBookingException("Rent amount must be greater than 0");
        }

        String status = normalise(dto.getBookingStatus());
        String paymentType = normalise(dto.getPaymentType());
        if (!List.of("CONFIRMED", "PENDING", STATUS_CANCELLED).contains(status)) {
            throw new InvalidBookingException("Booking status must be CONFIRMED, PENDING or CANCELLED");
        }
        if (!PAYMENT_FULL.equals(paymentType) && !PAYMENT_ADVANCE.equals(paymentType)) {
            throw new InvalidBookingException("Payment type must be FULL or ADVANCE");
        }

        checkDoubleBooking(hall.getHallName(), dto.getEventDate(), status, excludeId);

        BigDecimal rent = hall.getRentAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal paid = PAYMENT_FULL.equals(paymentType)
                ? rent
                : rent.multiply(advancePercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        booking.setCustomerName(dto.getCustomerName().trim());
        booking.setHallName(hall.getHallName());
        booking.setEventDate(dto.getEventDate());
        booking.setHallCapacity(hall.getCapacity());
        booking.setRentAmount(rent);
        booking.setBookingStatus(status);
        booking.setPaymentType(paymentType);
        booking.setAmountPaid(paid);
        booking.setBalanceAmount(rent.subtract(paid));
    }

    /** Same hall + same date is a conflict unless one of the two bookings is cancelled. */
    private void checkDoubleBooking(String hallName, LocalDate date, String newStatus, Integer excludeId) {
        if (STATUS_CANCELLED.equals(newStatus)) {
            return;
        }
        boolean clash = bookingRepository.findByHallNameIgnoreCaseAndEventDate(hallName, date).stream()
                .filter(b -> excludeId == null || !excludeId.equals(b.getBookingId()))
                .anyMatch(b -> !STATUS_CANCELLED.equalsIgnoreCase(b.getBookingStatus()));
        if (clash) {
            throw new BookingConflictException(hallName + " is already booked on " + date);
        }
    }

    private String normalise(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private HallBookingDTO toDto(MarriageHallBooking b) {
        HallBookingDTO dto = new HallBookingDTO();
        dto.setBookingId(b.getBookingId());
        dto.setCustomerName(b.getCustomerName());
        dto.setHallName(b.getHallName());
        dto.setEventDate(b.getEventDate());
        dto.setHallCapacity(b.getHallCapacity());
        dto.setRentAmount(b.getRentAmount());
        dto.setBookingStatus(b.getBookingStatus());
        dto.setPaymentType(b.getPaymentType());
        dto.setAmountPaid(b.getAmountPaid());
        dto.setBalanceAmount(b.getBalanceAmount());
        return dto;
    }
}
