# Exercises — Querying with Spring Data JPA

These exercises reinforce derived queries, JPQL, native SQL, and parameter binding. Each exercise uses a different theme — **build the full query layer yourself** (Repository, Service, Controller) and test with Postman.

---

## Exercise 1: Bookstore Search API

Extend a bookstore API with custom query endpoints.

### Database Setup

```sql
CREATE DATABASE bookstore_queries;
USE bookstore_queries;

CREATE TABLE book (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    author VARCHAR(100),
    genre VARCHAR(50),
    price DECIMAL(5,2),
    publication_year INT,
    rating DOUBLE,
    PRIMARY KEY (id)
);

INSERT INTO book (title, author, genre, price, publication_year, rating) VALUES
('Dune', 'Frank Herbert', 'Sci-Fi', 12.99, 1965, 8.6),
('1984', 'George Orwell', 'Dystopian', 9.99, 1949, 8.9),
('The Hobbit', 'J.R.R. Tolkien', 'Fantasy', 11.49, 1937, 8.5),
('Neuromancer', 'William Gibson', 'Sci-Fi', 10.99, 1984, 7.8),
('Brave New World', 'Aldous Huxley', 'Dystopian', 8.99, 1932, 8.1),
('The Name of the Wind', 'Patrick Rothfuss', 'Fantasy', 14.99, 2007, 8.7),
('Foundation', 'Isaac Asimov', 'Sci-Fi', 11.99, 1951, 8.3),
('Fahrenheit 451', 'Ray Bradbury', 'Dystopian', 7.99, 1953, 8.0);
```

### Tasks

1. Create Entity, Repository, Service, and Controller for `Book`.
2. **Derived query methods** in the Repository:
   - `findByAuthor`
   - `findByGenre`
   - `findByTitleContaining`
   - `findByRatingGreaterThan`
   - `findByPublicationYearBetween`
   - `findByGenreOrderByRatingDesc`
3. **JPQL queries:**
   - Find books with rating above a parameter, sorted by rating descending
   - Count books per genre
4. **Native SQL queries:**
   - Average price per genre
   - All books published before a given year
5. Create Controller endpoints for all queries and test with Postman.

---

## Exercise 2: Employee Search API

Extend an employee directory with filtering and analytics.

### Database Setup

```sql
CREATE DATABASE employee_queries;
USE employee_queries;

CREATE TABLE employee (
    id BIGINT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    department VARCHAR(50),
    salary DECIMAL(10,2),
    hire_date DATE,
    PRIMARY KEY (id)
);

INSERT INTO employee (first_name, last_name, department, salary, hire_date) VALUES
('Ana', 'Gomez', 'Engineering', 85000.00, '2020-03-15'),
('Leo', 'Park', 'Marketing', 62000.00, '2021-07-01'),
('Sara', 'Chen', 'Engineering', 92000.00, '2019-01-10'),
('Marco', 'Ruiz', 'Sales', 58000.00, '2022-06-20'),
('Priya', 'Sharma', 'Engineering', 78000.00, '2021-11-05'),
('James', 'Kim', 'Marketing', 65000.00, '2020-09-12'),
('Elena', 'Torres', 'Sales', 61000.00, '2023-02-28'),
('David', 'Novak', 'HR', 55000.00, '2022-04-15');
```

### Tasks

1. Build the full Entity + Repository + Service + Controller stack.
2. **Derived query methods:**
   - `findByDepartment`
   - `findByLastNameContaining`
   - `findBySalaryGreaterThan`
   - `findByHireDateBetween`
   - `findByDepartmentOrderBySalaryDesc`
3. **JPQL queries:**
   - Find employees earning above a given salary, sorted descending
   - Count employees per department
4. **Native SQL queries:**
   - Average salary per department
   - All employees hired after a given date
5. Expose all queries as GET endpoints and test with Postman.

---

## Exercise 3: Product Catalog API

Build a product catalog with search, filtering, and analytics.

### Database Setup

```sql
CREATE DATABASE product_catalog;
USE product_catalog;

CREATE TABLE product (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    brand VARCHAR(50),
    price DECIMAL(8,2),
    stock INT,
    PRIMARY KEY (id)
);

INSERT INTO product (product_name, category, brand, price, stock) VALUES
('Wireless Mouse', 'Electronics', 'TechBrand', 29.99, 150),
('Mechanical Keyboard', 'Electronics', 'TechBrand', 89.99, 75),
('Running Shoes', 'Sports', 'FitGear', 119.99, 40),
('Yoga Mat', 'Sports', 'FitGear', 24.99, 200),
('Coffee Maker', 'Kitchen', 'HomePlus', 49.99, 60),
('Blender', 'Kitchen', 'HomePlus', 39.99, 85),
('USB-C Hub', 'Electronics', 'QuickConnect', 45.99, 120),
('Water Bottle', 'Sports', 'FitGear', 14.99, 300);
```

### Tasks

1. Build Entity, Repository, Service, Controller.
2. **Derived query methods:**
   - `findByCategory`
   - `findByBrand`
   - `findByProductNameContaining`
   - `findByPriceLessThan`
   - `findByPriceBetween`
   - `findByStockGreaterThan`
   - `findByCategoryOrderByPriceAsc`
3. **JPQL queries:**
   - Find all products under a given price sorted by price ascending
   - Count products per category
   - Find products where stock is below a threshold (low-stock alert)
4. **Native SQL queries:**
   - Average price per brand
   - Total stock per category
5. Create endpoints and test everything with Postman.

---

## Exercise 4: Music Library API

Build a music library API with artist/genre filtering and analytics.

### Database Setup

```sql
CREATE DATABASE music_library;
USE music_library;

CREATE TABLE song (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    artist VARCHAR(100),
    album VARCHAR(100),
    genre VARCHAR(50),
    duration_seconds INT,
    release_year INT,
    PRIMARY KEY (id)
);

INSERT INTO song (title, artist, album, genre, duration_seconds, release_year) VALUES
('Bohemian Rhapsody', 'Queen', 'A Night at the Opera', 'Rock', 354, 1975),
('Stairway to Heaven', 'Led Zeppelin', 'Led Zeppelin IV', 'Rock', 482, 1971),
('Billie Jean', 'Michael Jackson', 'Thriller', 'Pop', 294, 1982),
('Smells Like Teen Spirit', 'Nirvana', 'Nevermind', 'Grunge', 301, 1991),
('Lose Yourself', 'Eminem', '8 Mile', 'Hip-Hop', 326, 2002),
('Rolling in the Deep', 'Adele', '21', 'Pop', 228, 2010),
('Hotel California', 'Eagles', 'Hotel California', 'Rock', 391, 1977),
('Shape of You', 'Ed Sheeran', 'Divide', 'Pop', 234, 2017);
```

### Tasks

1. Build the full stack (Entity, Repository, Service, Controller).
2. **Derived query methods:**
   - `findByArtist`
   - `findByGenre`
   - `findByTitleContaining`
   - `findByReleaseYearBetween`
   - `findByDurationSecondsGreaterThan`
   - `findByGenreOrderByReleaseYearDesc`
3. **JPQL queries:**
   - Find songs longer than a given duration, sorted by duration descending
   - Count songs per artist
4. **Native SQL queries:**
   - Average duration per genre
   - All songs released after a given year
5. Create endpoints and test with Postman.
