package com.example.springbootdemo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rooms",
        uniqueConstraints = @UniqueConstraint(name = "uk_room_hotel_number",
                columnNames = {"hotel_name", "room_number"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String hotelName;

    @Column(nullable = false)
    private String roomNumber;

    @Column(nullable = false)
    private int maxCapacity;
}
