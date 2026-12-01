package com.example.springbootdemo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BookingRequest(

        @NotBlank(message = "Hotel name is required")
        String hotelName,

        @NotBlank(message = "Room number is required")
        String roomNumber,

        @NotNull(message = "Check-in date is required (yyyy-MM-dd)")
        LocalDate checkInDate,

        @NotNull(message = "Check-out date is required (yyyy-MM-dd)")
        LocalDate checkOutDate,

        @NotNull(message = "Number of guests is required")
        @Min(value = 1, message = "At least 1 guest is required")
        Integer guests) {
}
