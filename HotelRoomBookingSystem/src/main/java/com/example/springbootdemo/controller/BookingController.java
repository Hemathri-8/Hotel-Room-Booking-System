package com.example.springbootdemo.controller;

import com.example.springbootdemo.dto.BookingRequest;
import com.example.springbootdemo.entity.Booking;
import com.example.springbootdemo.entity.Room;
import com.example.springbootdemo.exception.ApiException;
import com.example.springbootdemo.repository.BookingRepository;
import com.example.springbootdemo.repository.RoomRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    //Create a Room Booking
    @PostMapping
    public ResponseEntity<Booking> createBooking(@Valid @RequestBody BookingRequest request,
                                                 Authentication authentication) {
        Room room = validateBooking(request, 0L);

        Booking booking = Booking.builder()
                .hotelName(room.getHotelName())
                .roomNumber(room.getRoomNumber())
                .checkInDate(request.checkInDate())
                .checkOutDate(request.checkOutDate())
                .guests(request.guests())
                .userEmail(authentication.getName())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(bookingRepository.save(booking));
    }

    //view Bookings
    @GetMapping("/my")
    public ResponseEntity<List<Booking>> getMyBookings(Authentication authentication) {
        return ResponseEntity.ok(bookingRepository.findByUserEmail(authentication.getName()));
    }

    //Update Booking
    @PutMapping("/{id}")
    public ResponseEntity<Booking> updateBooking(@PathVariable Long id,
                                                 @Valid @RequestBody BookingRequest request,
                                                 Authentication authentication) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found!"));

        if (!booking.getUserEmail().equals(authentication.getName())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only update your own bookings!");
        }

        Room room = validateBooking(request, booking.getId());

        booking.setHotelName(room.getHotelName());
        booking.setRoomNumber(room.getRoomNumber());
        booking.setCheckInDate(request.checkInDate());
        booking.setCheckOutDate(request.checkOutDate());
        booking.setGuests(request.guests());

        return ResponseEntity.ok(bookingRepository.save(booking));
    }

    //Delete a Booking
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> cancelBooking(@PathVariable Long id, Authentication authentication) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found!"));

        if (!booking.getUserEmail().equals(authentication.getName())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only cancel your own bookings!");
        }

        bookingRepository.delete(booking);
        return ResponseEntity.ok(Map.of("message", "Booking cancelled successfully!"));
    }

    /**
     * Shared checks for create/update: dates, room exists, guest count within the
     * room's maximum capacity, and no overlapping booking. Returns the room.
     */
    private Room validateBooking(BookingRequest request, Long excludeBookingId) {
        LocalDate checkIn = request.checkInDate();
        LocalDate checkOut = request.checkOutDate();

        if (!checkOut.isAfter(checkIn)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Check-out date must be after check-in date!",
                    Map.of("checkOutDate", "Must be after the check-in date"));
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Check-in date cannot be in the past!",
                    Map.of("checkInDate", "Must be today or later"));
        }

        String hotel = request.hotelName().trim();
        String number = request.roomNumber().trim();

        Room room = roomRepository.findByHotelNameAndRoomNumber(hotel, number)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Room " + number + " does not exist at " + hotel + "."));

        if (request.guests() > room.getMaxCapacity()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Room " + number + " at " + hotel + " is full for this group: it allows a maximum of "
                            + room.getMaxCapacity() + " guest(s), but " + request.guests() + " were requested.",
                    Map.of("guests", "Maximum allowed is " + room.getMaxCapacity()));
        }

        if (bookingRepository.existsOverlappingBooking(hotel, number, checkIn, checkOut, excludeBookingId)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Room " + number + " at " + hotel + " is already booked for those dates!");
        }

        return room;
    }
}
