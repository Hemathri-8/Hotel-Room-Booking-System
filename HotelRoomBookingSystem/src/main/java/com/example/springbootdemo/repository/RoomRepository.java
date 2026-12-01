package com.example.springbootdemo.repository;

import com.example.springbootdemo.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByHotelNameAndRoomNumber(String hotelName, String roomNumber);
    boolean existsByHotelNameAndRoomNumber(String hotelName, String roomNumber);
    List<Room> findByHotelName(String hotelName);
}
