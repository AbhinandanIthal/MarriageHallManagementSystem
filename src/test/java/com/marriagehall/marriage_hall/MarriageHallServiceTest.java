package com.marriagehall.marriage_hall;

import com.marriagehall.marriage_hall.dto.HallBookingDTO;
import com.marriagehall.marriage_hall.entity.Hall;
import com.marriagehall.marriage_hall.entity.MarriageHallBooking;
import com.marriagehall.marriage_hall.exception.BookingConflictException;
import com.marriagehall.marriage_hall.exception.InvalidBookingException;
import com.marriagehall.marriage_hall.exception.ResourceNotFoundException;
import com.marriagehall.marriage_hall.repository.HallRepository;
import com.marriagehall.marriage_hall.repository.MarriageHallRepository;
import com.marriagehall.marriage_hall.service.MarriageHallServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Plain unit tests of the business rules - no database or Spring context needed. */
class MarriageHallServiceTest {

    private MarriageHallRepository bookingRepo;
    private HallRepository hallRepo;
    private MarriageHallServiceImpl service;

    @BeforeEach
    void setUp() {
        bookingRepo = mock(MarriageHallRepository.class);
        hallRepo = mock(HallRepository.class);
        service = new MarriageHallServiceImpl(bookingRepo, hallRepo, new BigDecimal("25"));

        when(hallRepo.findByHallNameIgnoreCase("Royal Palace Hall"))
                .thenReturn(Optional.of(new Hall("Royal Palace Hall", 500, new BigDecimal("150000.00"))));
        when(bookingRepo.save(any(MarriageHallBooking.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private HallBookingDTO validDto(String paymentType) {
        HallBookingDTO dto = new HallBookingDTO();
        dto.setCustomerName("Asha Rao");
        dto.setHallName("Royal Palace Hall");
        dto.setEventDate(LocalDate.now().plusDays(30));
        dto.setBookingStatus("confirmed");
        dto.setPaymentType(paymentType);
        dto.setRentAmount(new BigDecimal("1.00")); // tampered value must be ignored
        return dto;
    }

    @Test
    void rentAndCapacityComeFromTheSelectedHall() {
        HallBookingDTO saved = service.createBooking(validDto("FULL"));
        assertEquals(0, new BigDecimal("150000.00").compareTo(saved.getRentAmount()));
        assertEquals(500, saved.getHallCapacity());
        assertEquals("CONFIRMED", saved.getBookingStatus());
    }

    @Test
    void fullPaymentCollectsTheWholeRent() {
        HallBookingDTO saved = service.createBooking(validDto("full"));
        assertEquals(0, new BigDecimal("150000.00").compareTo(saved.getAmountPaid()));
        assertEquals(0, BigDecimal.ZERO.compareTo(saved.getBalanceAmount()));
    }

    @Test
    void advancePaymentCollectsConfiguredPercentage() {
        HallBookingDTO saved = service.createBooking(validDto("ADVANCE"));
        assertEquals(0, new BigDecimal("37500.00").compareTo(saved.getAmountPaid()));
        assertEquals(0, new BigDecimal("112500.00").compareTo(saved.getBalanceAmount()));
    }

    @Test
    void pastEventDateIsRejected() {
        HallBookingDTO dto = validDto("FULL");
        dto.setEventDate(LocalDate.now());
        assertThrows(InvalidBookingException.class, () -> service.createBooking(dto));
    }

    @Test
    void unknownHallIsRejected() {
        HallBookingDTO dto = validDto("FULL");
        dto.setHallName("Nowhere Hall");
        when(hallRepo.findByHallNameIgnoreCase("Nowhere Hall")).thenReturn(Optional.empty());
        assertThrows(InvalidBookingException.class, () -> service.createBooking(dto));
    }

    @Test
    void sameHallSameDateIsADoubleBooking() {
        MarriageHallBooking existing = new MarriageHallBooking();
        existing.setBookingId(7);
        existing.setBookingStatus("CONFIRMED");
        HallBookingDTO dto = validDto("FULL");
        when(bookingRepo.findByHallNameIgnoreCaseAndEventDate("Royal Palace Hall", dto.getEventDate()))
                .thenReturn(List.of(existing));
        assertThrows(BookingConflictException.class, () -> service.createBooking(dto));
    }

    @Test
    void cancelledBookingDoesNotBlockTheDate() {
        MarriageHallBooking cancelled = new MarriageHallBooking();
        cancelled.setBookingId(7);
        cancelled.setBookingStatus("CANCELLED");
        HallBookingDTO dto = validDto("FULL");
        when(bookingRepo.findByHallNameIgnoreCaseAndEventDate("Royal Palace Hall", dto.getEventDate()))
                .thenReturn(List.of(cancelled));
        assertEquals("Royal Palace Hall", service.createBooking(dto).getHallName());
    }

    @Test
    void updatingABookingDoesNotConflictWithItself() {
        MarriageHallBooking existing = new MarriageHallBooking();
        existing.setBookingId(7);
        existing.setBookingStatus("CONFIRMED");
        HallBookingDTO dto = validDto("FULL");
        when(bookingRepo.findById(7)).thenReturn(Optional.of(existing));
        when(bookingRepo.findByHallNameIgnoreCaseAndEventDate("Royal Palace Hall", dto.getEventDate()))
                .thenReturn(List.of(existing));
        assertEquals("Royal Palace Hall", service.updateBooking(7, dto).getHallName());
    }

    @Test
    void missingBookingGives404() {
        when(bookingRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getBookingById(99));
        assertThrows(ResourceNotFoundException.class, () -> service.cancelBooking(99));
    }

    @Test
    void reportDateRangeMustBeInOrder() {
        assertThrows(InvalidBookingException.class,
                () -> service.getByDateRange(LocalDate.now().plusDays(5), LocalDate.now()));
    }
}
