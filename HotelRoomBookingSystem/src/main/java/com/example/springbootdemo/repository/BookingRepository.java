package com.example.springbootdemo.repository;

import com.example.springbootdemo.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserEmail(String userEmail);

    // True if another booking for the same room overlaps [checkIn, checkOut).
    // Pass excludeId = 0 when creating; pass the booking's own id when updating.
    @Query("select count(b) > 0 from Booking b " +
            "where b.hotelName = :hotelName and b.roomNumber = :roomNumber " +
            "and b.checkInDate < :checkOut and b.checkOutDate > :checkIn " +
            "and b.id <> :excludeId")
    boolean existsOverlappingBooking(@Param("hotelName") String hotelName,
                                     @Param("roomNumber") String roomNumber,
                                     @Param("checkIn") LocalDate checkIn,
                                     @Param("checkOut") LocalDate checkOut,
                                     @Param("excludeId") Long excludeId);

    // Used when lowering a room's capacity: any current/future booking with more guests?
    boolean existsByHotelNameAndRoomNumberAndCheckOutDateGreaterThanAndGuestsGreaterThan(
            String hotelName, String roomNumber, LocalDate date, Integer guests);
}
