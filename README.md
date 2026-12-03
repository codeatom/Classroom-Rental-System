# Classroom Rental

A console-based classroom rental system. Users can browse classrooms, search for availability, and create bookings; staff can manage customers, classrooms, and bookings through role-based menus.

All data is persisted in a MySQL database. The database schema and seed data are applied automatically on startup, so no manual SQL setup is required.

## Features

- **Public menu** (no login required)
  - View all classrooms
  - Search available classrooms by capacity, equipment, and accessibility
  - Create an account (individual or company customer)
  - Login to book a room

- **Customer dashboard**
  - Book a classroom and manage personal bookings (view, add comments, cancel)
  - Update customer/account information
  - Delete own account

- **Admin menu**
  - Manage customers (view, create, update, delete)
  - Manage bookings (create on behalf of a customer, view, update, cancel)
  - Manage classrooms (create, view, update, delete)

- **Super admin menu**
  - Everything an admin can do, plus creating additional administrators

- **Booking rules** enforced at the database and service layers
  - End time must be after start time
  - Overlapping bookings for the same classroom are rejected (`BookingConflictException`)
  - Booking status: `CONFIRMED` or `CANCELLED`

## Tech Stack

| Component | Version / Notes |
|-----------|-----------------|
| Java      | 27              |
| Build     | Maven           |
| Database  | MySQL           |
| Dependency | `com.mysql:mysql-connector-j` (JDBC) |

No web frameworks or third-party libraries beyond the MySQL JDBC driver.

## Prerequisites

- Java 27 (JDK)
- Maven 3.8+
- A running MySQL server (default: `localhost:3306`)

## Configuration

Database connection settings are read from environment variables with sensible defaults:

| Variable       | Default                                                |
|----------------|--------------------------------------------------------|
| `DB_URL`       | `jdbc:mysql://localhost:3306/classroom_rental?serverTimezone=UTC` |
| `DB_USER`      | `root`                                                 |
| `DB_PASSWORD`  | `1234`                                                 |

Example (PowerShell):

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "your_password"
mvn exec:java
```

## Setup and Run

```bash
# 1. Compile
mvn compile

# 2. Run the application
mvn exec:java
```

On first run, `DatabaseInitializer` will:

1. Execute `src/main/resources/schema.sql`, creating the `classroom_rental` database and its tables (`users`, `customers`, `classrooms`, `bookings`).
2. Seed 20 classrooms (capacities from 10 to 120, with whiteboards/projectors).
3. Create the default super administrator if it does not exist.

### Default Credentials

| Role        | Username | Password   |
|-------------|----------|------------|
| Super admin | `admin`  | `admin1234`|

## Project Structure

```
ClassroomRental/
├── pom.xml
├── docs/
│   └── architecture/
│       └── domain-model.md          # Domain model documentation
└── src/
    ├── main/
    │   ├── java/app/rental/classroom/
    │   │   ├── Main.java            # Entry point
    │   │   ├── database/            # JDBC connection + schema initialization
    │   │   ├── model/               # User, Customer (Individual/Company), Classroom, Booking, ...
    │   │   ├── repository/          # Data access (interface + JDBC implementation)
    │   │   ├── service/             # Business logic (authentication, bookings, customers, classrooms, users)
    │   │   ├── ui/                  # Console menus (public, customer, admin, super admin)
    │   │   ├── exception/           # Domain-specific exceptions
    │   │   └── util/                # PasswordUtil (hashing), DateTimeUtil
    │   └── resources/
    │       └── schema.sql           # Database schema + seed data
    └── test/
```

## Architecture

The application follows a layered architecture:

```
ui  →  service  →  repository  →  database (MySQL via JDBC)
```

- **`ui`** – Menu-driven console interfaces (`ConsoleMenu`, `CustomerDashboard`, `AdminMenu`, `SuperAdminMenu`, plus sub-menus for classrooms, customers, and bookings).
- **`service`** – Interfaces and implementations for business rules (authentication, conflict checking, CRUD operations).
- **`repository`** – Interfaces and JDBC implementations mapping to the four database tables.
- **`model`** – Plain domain objects, including `Customer` as an abstract type with `Individual` and `Company` variants, and `UserRole` (`SUPER_ADMIN`, `ADMIN`, `CUSTOMER`).
- **`exception`** – Domain-specific exceptions such as `BookingConflictException`, `AuthenticationException`, `InvalidBookingException`, and `ClassroomNotFoundException`.

Passwords are stored as salted hashes (see `util/PasswordUtil`); plaintext passwords are never persisted.

## Equipment Types

Classrooms can be tagged with the following equipment: `PROJECTOR`, `WHITEBOARD`, `COMPUTER`, `MICROPHONE`, `SPEAKERS`, `VIDEO_CONFERENCING`.
