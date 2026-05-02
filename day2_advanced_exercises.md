# Advanced Exercises — Querying with Spring Data JPA

These exercises are **optional** and designed for students who want an extra challenge. They combine derived queries, JPQL, native SQL, and more complex business logic.

---

## Exercise 1: Flight Booking Analytics API

Build an API for an airline that provides advanced search and analytics on flight data.

### Database Setup

```sql
CREATE DATABASE flight_analytics;
USE flight_analytics;

CREATE TABLE flight (
    id BIGINT NOT NULL AUTO_INCREMENT,
    flight_number VARCHAR(10) NOT NULL,
    airline VARCHAR(50),
    origin VARCHAR(50),
    destination VARCHAR(50),
    departure_date DATE,
    price DECIMAL(8,2),
    seats_available INT,
    PRIMARY KEY (id)
);

INSERT INTO flight (flight_number, airline, origin, destination, departure_date, price, seats_available) VALUES
('AA101', 'American Airlines', 'New York', 'Los Angeles', '2025-05-10', 320.00, 45),
('AA102', 'American Airlines', 'Los Angeles', 'New York', '2025-05-11', 310.00, 60),
('DL200', 'Delta', 'Chicago', 'Miami', '2025-05-10', 250.00, 30),
('DL201', 'Delta', 'Miami', 'Chicago', '2025-05-12', 275.00, 55),
('UA300', 'United', 'San Francisco', 'Seattle', '2025-05-09', 180.00, 80),
('UA301', 'United', 'Seattle', 'San Francisco', '2025-05-13', 195.00, 70),
('AA103', 'American Airlines', 'New York', 'Miami', '2025-05-15', 280.00, 20),
('DL202', 'Delta', 'Atlanta', 'Denver', '2025-05-14', 220.00, 90),
('UA302', 'United', 'Denver', 'Los Angeles', '2025-05-16', 210.00, 65),
('AA104', 'American Airlines', 'Chicago', 'Los Angeles', '2025-05-17', 350.00, 10);
```

### Tasks

1. Build the full Entity + Repository + Service + Controller.
2. **Derived query methods:**
   - `findByAirline`
   - `findByOrigin`
   - `findByDestination`
   - `findByDepartureDateBetween`
   - `findByPriceLessThan`
   - `findBySeatsAvailableGreaterThan`
   - `findByOriginAndDestination`
   - `findByAirlineOrderByPriceAsc`
3. **JPQL queries:**
   - Find flights from a given origin with price below a threshold, sorted by price
   - Count flights per airline
   - Find the cheapest flight between two cities (origin + destination as params)
4. **Native SQL queries:**
   - Average price per airline
   - Total available seats per origin city
   - Flights departing in the next 7 days from a given origin (use date comparison)
5. Expose all as endpoints and test with Postman.

### Stretch Goals

- Add a `PATCH /flights/{id}/book` endpoint that decreases `seats_available` by 1 (and throws an error if seats = 0).
- Add a `GET /flights/routes` endpoint that returns all unique origin-destination pairs (use `DISTINCT` in a native query).
- Return `ResponseEntity` with proper HTTP status codes for all endpoints.

---

## Exercise 2: Real Estate Listings API

Build a property listing API with advanced search and market analytics.

### Database Setup

```sql
CREATE DATABASE real_estate;
USE real_estate;

CREATE TABLE property (
    id BIGINT NOT NULL AUTO_INCREMENT,
    address VARCHAR(200) NOT NULL,
    city VARCHAR(50),
    property_type VARCHAR(30),
    bedrooms INT,
    bathrooms INT,
    square_meters INT,
    price DECIMAL(12,2),
    listed_date DATE,
    status VARCHAR(20) DEFAULT 'AVAILABLE',
    PRIMARY KEY (id)
);

INSERT INTO property (address, city, property_type, bedrooms, bathrooms, square_meters, price, listed_date, status) VALUES
('123 Oak St', 'Austin', 'House', 3, 2, 150, 350000.00, '2025-03-01', 'AVAILABLE'),
('456 Elm Ave', 'Austin', 'Apartment', 2, 1, 85, 220000.00, '2025-03-05', 'AVAILABLE'),
('789 Pine Rd', 'Dallas', 'House', 4, 3, 200, 480000.00, '2025-02-20', 'SOLD'),
('101 Maple Dr', 'Houston', 'Condo', 1, 1, 60, 175000.00, '2025-03-10', 'AVAILABLE'),
('202 Cedar Ln', 'Dallas', 'Apartment', 2, 2, 95, 260000.00, '2025-03-15', 'PENDING'),
('303 Birch Blvd', 'Austin', 'House', 5, 4, 280, 620000.00, '2025-01-18', 'AVAILABLE'),
('404 Walnut Way', 'Houston', 'Condo', 2, 1, 70, 195000.00, '2025-04-01', 'AVAILABLE'),
('505 Spruce Ct', 'Dallas', 'House', 3, 2, 160, 390000.00, '2025-03-25', 'PENDING');
```

### Tasks

1. Build the full stack.
2. **Derived query methods:**
   - `findByCity`
   - `findByPropertyType`
   - `findByStatus`
   - `findByBedroomsGreaterThanEqual`
   - `findByPriceBetween`
   - `findByCityAndPropertyType`
   - `findByCityOrderByPriceAsc`
   - `findByAddressContaining`
3. **JPQL queries:**
   - Find available properties in a city under a max price, sorted by price
   - Count properties per city
   - Count properties per status
4. **Native SQL queries:**
   - Average price per city
   - Average price per property type
   - Total square meters of available properties per city
   - The most expensive property in each city (`MAX(price)` grouped by city)
5. Expose all as endpoints and test with Postman.

### Stretch Goals

- Add a `PATCH /properties/{id}/status` endpoint to change status (validate: only `AVAILABLE`, `PENDING`, `SOLD` are allowed).
- Add a combined search endpoint: `GET /properties/search?city=Austin&minBedrooms=2&maxPrice=500000` that filters by all three (use JPQL with multiple optional params or build a custom query).
- Return `ResponseEntity` with appropriate HTTP codes.

---

## Exercise 3: Student Grades API with Multi-Entity Queries

Build a student management API that requires querying across **two related entities**: `Student` and `Enrollment`. This exercise previews JPA relationships (covered in future lessons) but you can model it with native SQL joins for now.

### Database Setup

```sql
CREATE DATABASE student_grades;
USE student_grades;

CREATE TABLE student (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    major VARCHAR(50),
    gpa DOUBLE,
    PRIMARY KEY (id)
);

CREATE TABLE enrollment (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT,
    course_name VARCHAR(100),
    semester VARCHAR(20),
    grade VARCHAR(2),
    PRIMARY KEY (id),
    FOREIGN KEY (student_id) REFERENCES student(id)
);

INSERT INTO student (student_name, email, major, gpa) VALUES
('Maya Chen', 'maya@uni.edu', 'Computer Science', 3.8),
('James Park', 'james@uni.edu', 'Mathematics', 3.5),
('Sara Gomez', 'sara@uni.edu', 'Computer Science', 3.9),
('Leo Kim', 'leo@uni.edu', 'Physics', 3.2),
('Priya Patel', 'priya@uni.edu', 'Mathematics', 3.7);

INSERT INTO enrollment (student_id, course_name, semester, grade) VALUES
(1, 'Data Structures', 'Fall 2025', 'A'),
(1, 'Databases', 'Fall 2025', 'A-'),
(2, 'Calculus III', 'Fall 2025', 'B+'),
(2, 'Linear Algebra', 'Fall 2025', 'A'),
(3, 'Algorithms', 'Fall 2025', 'A'),
(3, 'Data Structures', 'Spring 2025', 'A'),
(4, 'Quantum Mechanics', 'Fall 2025', 'B'),
(4, 'Calculus III', 'Fall 2025', 'B-'),
(5, 'Calculus III', 'Fall 2025', 'A-'),
(5, 'Statistics', 'Fall 2025', 'A');
```

### Tasks

1. Build Entity, Repository, Service, Controller for **both** `Student` and `Enrollment`.
2. **Student derived queries:**
   - `findByMajor`
   - `findByGpaGreaterThan`
   - `findByStudentNameContaining`
3. **Enrollment derived queries:**
   - `findByStudentId`
   - `findBySemester`
   - `findByCourseName`
   - `findByGrade`
4. **JPQL queries (on Student):**
   - Find students with GPA above a threshold, sorted by GPA descending
   - Count students per major
5. **Native SQL queries (cross-table):**
   - Count enrollments per student (join student + enrollment, group by student name)
   - Average GPA per major
   - Find all students enrolled in a specific course (join)
   - Find the student(s) with the most enrollments
6. Expose all as endpoints and test with Postman.

### Stretch Goals

- Add a `GET /students/{id}/enrollments` endpoint that returns all enrollments for a given student.
- Write a native query that returns each student's name alongside the number of 'A' or 'A-' grades they received.
- Use `ResponseEntity` and return 404 when a student ID is not found.
