package com.example.springbootdemo.controller;

import com.example.springbootdemo.dto.RoomCapacityRequest;
import com.example.springbootdemo.dto.RoomRequest;
import com.example.springbootdemo.dto.RoomResponse;
import com.example.springbootdemo.entity.Room;
import com.example.springbootdemo.exception.ApiException;
import com.example.springbootdemo.repository.BookingRepository;
import com.example.springbootdemo.repository.RoomRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    // Create a room with its maximum capacity
    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request) {
        String hotel = request.hotelName().trim();
        String number = request.roomNumber().trim();

        if (roomRepository.existsByHotelNameAndRoomNumber(hotel, number)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Room " + number + " already exists at " + hotel + ".");
        }

        Room room = roomRepository.save(Room.builder()
                .hotelName(hotel)
                .roomNumber(number)
                .maxCapacity(request.maxCapacity())
                .build());

        return ResponseEntity.status(HttpStatus.CREATED).body(RoomResponse.from(room));
    }

    // List rooms (optionally for one hotel) - shows the max number of people allowed
    @GetMapping
    public List<RoomResponse> listRooms(@RequestParam(required = false) String hotelName) {
        List<Room> rooms = (hotelName == null || hotelName.isBlank())
                ? roomRepository.findAll()
                : roomRepository.findByHotelName(hotelName.trim());
        return rooms.stream().map(RoomResponse::from).toList();
    }

    @GetMapping("/{id}")
    public RoomResponse getRoom(@PathVariable Long id) {
        return RoomResponse.from(findRoom(id));
    }

    // Change a room's maximum capacity
    @PutMapping("/{id}/capacity")
    public RoomResponse updateCapacity(@PathVariable Long id, @Valid @RequestBody RoomCapacityRequest request) {
        Room room = findRoom(id);

        boolean conflictsWithBookings = bookingRepository
                .existsByHotelNameAndRoomNumberAndCheckOutDateGreaterThanAndGuestsGreaterThan(
                        room.getHotelName(), room.getRoomNumber(), LocalDate.now(), request.maxCapacity());
        if (conflictsWithBookings) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Cannot lower capacity to " + request.maxCapacity()
                            + ": an upcoming booking for this room already has more guests than that.");
        }

        room.setMaxCapacity(request.maxCapacity());
        return RoomResponse.from(roomRepository.save(room));
    }

    private Room findRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Room with id " + id + " not found."));
    }
}
