package com.example.springbootdemo.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class BookingRequest {
    private String hotelName;
    private String roomNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
}