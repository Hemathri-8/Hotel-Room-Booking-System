# 🏨 Hotel Room Booking System

A RESTful backend **Hotel Room Booking System** developed in **Java** using **Spring Boot**, **Spring Security (JWT)**, and **Spring Data JPA**.

This project allows users to **register, log in securely, book hotel rooms, and check room availability** through protected REST API endpoints.

## ✨ Features

- 🔐 User registration and login authentication
- 🎟️ Stateless JWT (JSON Web Token) generation and validation
- 🔑 Password encryption using BCrypt (`PasswordEncoder`)
- 🛏️ Book hotel rooms with check-in and check-out dates
- 📅 Automatic date-overlap validation to prevent double-booking the same room
- 👤 Fetch booking history linked to the authenticated user's email
- 🛡️ Role/token-based endpoint protection using Spring Security filters
- 🧱 Clean layered architecture (`Controller`, `DTO`, `Entity`, `Repository`, `Security`)

## 🛠️ Technologies Used

- **Java**
- **Spring Boot**
- **Spring Web (REST API)**
- **Spring Security**
- **JSON Web Tokens (JJWT)**
- **Spring Data JPA / Hibernate**
- **MySQL**
- **Lombok**
- **Maven**

## 📂 Project Structure

```text
HotelRoomBookingSystem/
│
├── src/main/java/com/example/springbootdemo/
│   ├── controller/
│   │   ├── AuthController.java
│   │   └── BookingController.java
│   ├── dto/
│   │   ├── AuthRequest.java
│   │   └── AuthResponse.java
│   ├── entity/
│   │   ├── User.java
│   │   └── Booking.java
│   ├── repository/
│   │   ├── UserRepository.java
│   │   └── BookingRepository.java
│   ├── security/
│   │   ├── JwtUtil.java
│   │   └── SecurityConfig.java
│   └── SpringBootDemoApplication.java
│
├── src/main/resources/
│   └── application.properties
│
├── pom.xml
└── README.md
