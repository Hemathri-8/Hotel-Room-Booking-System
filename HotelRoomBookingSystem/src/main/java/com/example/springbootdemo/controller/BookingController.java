package com.example.springbootdemo.controller;

import com.example.springbootdemo.dto.BookingRequest;
import com.example.springbootdemo.entity.Booking;
import com.example.springbootdemo.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingRepository bookingRepository;

    //Create a Room Booking
    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request, Authentication authentication) {
        if (request.getCheckInDate() == null || request.getCheckOutDate() == null
                || !request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            return ResponseEntity.badRequest().body("Error: Check-out date must be after check-in date!");
        }

        boolean isAlreadyBooked = bookingRepository
                .existsByHotelNameAndRoomNumberAndCheckInDateLessThanAndCheckOutDateGreaterThan(
                        request.getHotelName(),
                        request.getRoomNumber(),
                        request.getCheckOutDate(),
                        request.getCheckInDate()
                );

        if (isAlreadyBooked) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Error: Room " + request.getRoomNumber() + " at " + request.getHotelName()
                            + " is already booked for those dates!");
        }

        String loggedInEmail = authentication.getName();

        Booking booking = Booking.builder()
                .hotelName(request.getHotelName())
                .roomNumber(request.getRoomNumber())
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .userEmail(loggedInEmail)
                .build();

        Booking savedBooking = bookingRepository.save(booking);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBooking);
    }

    //view Bookings
    @GetMapping("/my")
    public ResponseEntity<List<Booking>> getMyBookings(Authentication authentication) {
        String loggedInEmail = authentication.getName();
        return ResponseEntity.ok(bookingRepository.findByUserEmail(loggedInEmail));
    }

    //Update Booking
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBooking(@PathVariable Long id,
                                           @RequestBody BookingRequest request,
                                           Authentication authentication) {
        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: Booking not found!");
        }

        if (!booking.getUserEmail().equals(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Error: You can only update your own bookings!");
        }

        if (request.getCheckInDate() == null || request.getCheckOutDate() == null
                || !request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            return ResponseEntity.badRequest().body("Error: Check-out date must be after check-in date!");
        }

        booking.setHotelName(request.getHotelName());
        booking.setRoomNumber(request.getRoomNumber());
        booking.setCheckInDate(request.getCheckInDate());
        booking.setCheckOutDate(request.getCheckOutDate());

        Booking updatedBooking = bookingRepository.save(booking);
        return ResponseEntity.ok(updatedBooking);
    }

    //Delete a Booking
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id, Authentication authentication) {
        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: Booking not found!");
        }

        if (!booking.getUserEmail().equals(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Error: You can only cancel your own bookings!");
        }

        bookingRepository.delete(booking);
        return ResponseEntity.ok("Booking cancelled successfully!");
    }
}