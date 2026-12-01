package com.example.springbootdemo.dto;

import com.example.springbootdemo.entity.Room;

public record RoomResponse(Long id, String hotelName, String roomNumber, int maxCapacity) {

    public static RoomResponse from(Room r) {
        return new RoomResponse(r.getId(), r.getHotelName(), r.getRoomNumber(), r.getMaxCapacity());
    }
}
