# Car Rental System

A full-stack car rental management system built with Java Spring Boot, React, and PostgreSQL. Features user authentication, role-based access control, and intelligent date range availability checking.

## Technology Stack

### Backend
- **Java 17** - Core programming language
- **Spring Boot 3.2.0** - Application framework
- **Spring Data JPA** - Database abstraction
- **Spring Security** - Authentication & authorization
- **PostgreSQL** - Production database
- **JWT** - Token-based authentication
- **Gradle** - Build tool

### Frontend
- **React 18.2.0** - UI library
- **Axios** - HTTP client
- **CSS3** - Styling

## Features

- ✅ Three car types (Sedan, SUV, Van) with limited inventory
- ✅ Date and time-based reservations
- ✅ Day-by-day availability checking for date ranges
- ✅ User authentication with JWT
- ✅ Role-based access control (Admin/User)
- ✅ User overlap prevention
- ✅ Automatic inventory management
- ✅ Comprehensive unit tests

## System Design

### Architecture Overview

```mermaid
graph TB
    subgraph "Client Layer"
        UI[React Frontend Application<br/>localhost:3000]
    end
    
    subgraph "Application Layer"
        API[REST API<br/>Spring Boot<br/>localhost:8080]
        Security[Spring Security<br/>JWT Authentication]
    end
    
    subgraph "Business Logic Layer"
        CarService[CarService<br/>Car Management Service]
        ResService[ReservationService<br/>Reservation Management Service]
        UserService[UserService<br/>User Management Service]
        JwtService[JwtService<br/>JWT Token Service]
    end
    
    subgraph "Data Access Layer"
        CarRepo[CarRepository<br/>JPA Repository]
        ResRepo[ReservationRepository<br/>JPA Repository]
        UserRepo[UserRepository<br/>JPA Repository]
    end
    
    subgraph "Data Layer"
        DB[(PostgreSQL Database<br/>rentalcar)]
    end
    
    UI -->|HTTP/REST| API
    API --> Security
    Security --> CarService
    Security --> ResService
    Security --> UserService
    Security --> JwtService
    API --> CarService
    API --> ResService
    API --> UserService
    CarService --> CarRepo
    ResService --> CarRepo
    ResService --> ResRepo
    UserService --> UserRepo
    CarRepo -->|JPA/Hibernate| DB
    ResRepo -->|JPA/Hibernate| DB
    UserRepo -->|JPA/Hibernate| DB
```

### Component Diagram

```mermaid
graph LR
    subgraph "Frontend Components"
        A[App.js]
        B[CarList]
        C[ReservationForm]
        D[ReservationList]
        E1[Login]
        E2[AdminPanel]
        E3[AuthContext]
        A --> B
        A --> C
        A --> D
        A --> E1
        A --> E2
        A --> E3
    end
    
    subgraph "Backend Controllers"
        F1[CarController]
        F2[ReservationController]
        F3[AuthController]
    end
    
    subgraph "Service Layer"
        G1[CarService]
        G2[ReservationService]
        G3[UserService]
        G4[JwtService]
    end
    
    B -->|GET /api/cars| F1
    C -->|POST /api/reservations| F2
    D -->|GET /api/reservations| F2
    D -->|DELETE /api/reservations/:id| F2
    E1 -->|POST /api/auth/login| F3
    E1 -->|POST /api/auth/register| F3
    E2 -->|POST /api/cars| F1
    
    F1 --> G1
    F2 --> G2
    F3 --> G3
    F3 --> G4
    F2 --> G1
    
    G1 --> CarRepo[CarRepository]
    G2 --> ResRepo[ReservationRepository]
    G3 --> UserRepo[UserRepository]
```

### Database ER Diagram

```mermaid
erDiagram
    USER ||--o{ RESERVATION : "makes"
    CAR ||--o{ RESERVATION : "has"
    
    USER {
        bigint id PK
        varchar username UK
        varchar password
        varchar role "USER|ADMIN"
    }
    
    CAR {
        bigint id PK
        varchar type "SEDAN|SUV|VAN"
        int total_count
        int available_count
    }
    
    RESERVATION {
        bigint id PK
        varchar car_type FK
        bigint user_id FK
        timestamp start_date_time
        timestamp end_date_time
        int number_of_days
        varchar customer_name
        timestamp created_at
    }
```

### Key Business Logic Flow

```mermaid
flowchart TD
    Start([User Creates Reservation]) --> Input[Input: Car Type, Date, Days]
    Input --> Validate1{Validate Date<br/>Is in Future?}
    Validate1 -->|No| Error1[Return Error: Invalid Date]
    Validate1 -->|Yes| CheckUserOverlap[Check User Overlapping Reservations]
    CheckUserOverlap --> CheckOverlap{User Has<br/>Overlapping?}
    CheckOverlap -->|Yes| Error3[Return Error: User Has Overlapping]
    CheckOverlap -->|No| GetTotalCars[Get Total Car Count<br/>for Car Type]
    GetTotalCars --> CheckDateRange[Check Date Range Availability<br/>isDateRangeAvailable]
    CheckDateRange --> LoopDays[Loop Through Each Day<br/>in Date Range]
    LoopDays --> CountReservations[Count Active Reservations<br/>on This Day]
    CountReservations --> CheckDay{Reservations >=<br/>Total Cars?}
    CheckDay -->|Yes| Error2[Return Error: Car Unavailable<br/>on This Day]
    CheckDay -->|No| NextDay{More Days<br/>to Check?}
    NextDay -->|Yes| LoopDays
    NextDay -->|No| CreateRes[Create Reservation Record<br/>Link to User]
    CreateRes --> Success[Return Success]
    Error1 --> End([End])
    Error2 --> End
    Error3 --> End
    Success --> End
```

## How to Run

### Prerequisites

- Java 17 or higher
- Node.js 16+ and npm
- PostgreSQL 12+

### Step 1: Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE rentalcar;
```

Update database credentials in `src/main/resources/application.properties` if needed:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/rentalcar
spring.datasource.username=postgres
spring.datasource.password=your_password
```

Or use environment variable:

```bash
# Windows PowerShell
$env:DB_PASSWORD="your_password"

# Linux/Mac
export DB_PASSWORD="your_password"
```

### Step 2: Start Backend

**Windows:**
```bash
.\gradlew.bat bootRun
```

**Linux/Mac:**
```bash
chmod +x gradlew
./gradlew bootRun
```

The backend will start on `http://localhost:8080`

The application automatically initializes with:
- 5 Sedans
- 3 SUVs
- 2 Vans
- Admin user (username: `admin`, password: `admin`)

### Step 3: Start Frontend

Open a new terminal and navigate to the frontend directory:

```bash
cd frontend
npm install    # First time only
npm start
```

The frontend will start on `http://localhost:3000`

### Step 4: Use the Application

1. Open `http://localhost:3000` in your browser
2. Login with admin account (`admin`/`admin`) or register a new user
3. View available cars
4. Create reservations
5. Manage reservations (admins can see all, users see only their own)

## Default Credentials

**Admin Account:**
- Username: `admin`
- Password: `admin`

**Regular Users:**
- Register through the UI (default role: USER)

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### Cars
- `GET /api/cars` - Get all cars (Public)
- `POST /api/cars` - Create/update car inventory (Admin only)

### Reservations
- `GET /api/reservations` - Get reservations (User: own only, Admin: all)
- `POST /api/reservations` - Create reservation (Authenticated)
- `DELETE /api/reservations/{id}` - Cancel reservation (User: own only, Admin: all)

## Running Tests

```bash
# Run all tests
./gradlew test

# Generate test coverage report
./gradlew test jacocoTestReport

# View coverage report
# Open: build/reports/jacoco/test/html/index.html
```

## Project Structure

```
RentalCar/
├── src/
│   ├── main/
│   │   ├── java/com/rentalcar/
│   │   │   ├── model/          # Entity classes
│   │   │   ├── repository/     # JPA repositories
│   │   │   ├── service/         # Business logic
│   │   │   ├── controller/      # REST controllers
│   │   │   └── config/         # Configuration
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/rentalcar/service/  # Unit tests
├── frontend/
│   ├── src/
│   │   ├── components/         # React components
│   │   ├── context/            # Auth context
│   │   ├── App.js
│   │   └── index.js
│   └── package.json
├── build.gradle
└── README.md
```

## Key Features Explained

### Smart Availability Algorithm

The system checks availability day-by-day for the entire date range, not just a simple count. This ensures users get the car for the complete period they requested.

**Example:**
- Request: Jan 10-13 (3 days)
- Total cars: 5
- Check:
  - Jan 10: 3 reservations → Available
  - Jan 11: 5 reservations → **Unavailable** (fully booked)
  - Jan 12: 4 reservations → Available
- Result: **Unavailable** (Jan 11 is fully booked)

### User Overlap Prevention

Users cannot book overlapping time slots. If a user already has a reservation from Jan 11-13, they cannot book Jan 10-12 because it overlaps.

### Automatic Inventory Management

When a reservation is cancelled, the car inventory is automatically restored (available count incremented).

## License

This project is for demonstration purposes.
