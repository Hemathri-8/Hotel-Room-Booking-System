-- Run in MySQL Workbench / CLI against hotel_room_booking_db
-- Hibernate (ddl-auto=update) creates the new column/table automatically on startup.
-- Only needed if you ALREADY have users/bookings in the database:

USE hotel_room_booking_db;

-- 1) Give old users a username (new signups always provide one)
UPDATE users
SET username = CONCAT(LOWER(SUBSTRING_INDEX(email, '@', 1)), '_', id)
WHERE username IS NULL;

-- 2) Old bookings have no guest count -> default to 1
UPDATE bookings SET guests = 1 WHERE guests IS NULL OR guests = 0;

-- 3) Create rooms for hotels/rooms that old bookings already use (capacity 2 as a default)
INSERT INTO rooms (hotel_name, room_number, max_capacity)
SELECT DISTINCT hotel_name, room_number, 2 FROM bookings
WHERE (hotel_name, room_number) NOT IN (SELECT hotel_name, room_number FROM rooms);

-- ---- Handy verification queries ----
SELECT id, full_name, username, email, LEFT(password, 7) AS hash_prefix, LENGTH(password) AS hash_len FROM users;  -- BCrypt hashes start with $2a$ and are 60 chars
SELECT * FROM rooms;
SELECT * FROM bookings;
