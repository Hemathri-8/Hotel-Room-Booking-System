package com.example.springbootdemo.repository;

import com.example.springbootdemo.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserEmail(String userEmail);

    boolean existsByHotelNameAndRoomNumberAndCheckInDateLessThanAndCheckOutDateGreaterThan(
            String hotelName,
            String roomNumber,
            LocalDate checkOutDate,
            LocalDate checkInDate
    );
}