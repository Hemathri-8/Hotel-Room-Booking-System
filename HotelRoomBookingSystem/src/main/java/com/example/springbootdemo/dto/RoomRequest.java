package com.example.springbootdemo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RoomRequest(

        @NotBlank(message = "Hotel name is required")
        String hotelName,

        @NotBlank(message = "Room number is required")
        String roomNumber,

        @NotNull(message = "Maximum capacity is required")
        @Min(value = 1, message = "Maximum capacity must be at least 1")
        @Max(value = 20, message = "Maximum capacity cannot exceed 20")
        Integer maxCapacity) {
}
