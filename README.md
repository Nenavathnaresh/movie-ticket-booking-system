# 🎬 Cineverse – Movie Ticket Booking System

A full-stack movie ticket booking application built using **Java, Spring Boot, PostgreSQL, and Angular**.

Cineverse allows users to explore movies, discover theatres and showtimes, select seats, book movie tickets, complete payments, and manage their bookings through a responsive web application.

The project follows a layered backend architecture with RESTful APIs, JWT-based authentication, role-based authorization, and database version management using Flyway.

---

## 🚀 Tech Stack

### Backend
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- PostgreSQL
- Flyway Database Migration
- JWT Authentication
- Maven
- Bean Validation

### Frontend
- Angular 17
- TypeScript
- HTML5
- CSS3
- RxJS
- Angular Router
- Lucide Icons

### Database
- PostgreSQL
- Flyway for schema versioning and database migrations

### Tools
- IntelliJ IDEA
- Visual Studio Code
- Postman
- Git & GitHub

---

## ✨ Features

### 👤 Authentication & User Management
- User registration and login.
- JWT-based authentication.
- Access token and refresh token management.
- Refresh token rotation.
- Token revocation and logout.
- Password encryption using BCrypt.
- Role-based access control.
- User profile management.
- Change password functionality.

### 🎥 Movie Management
- Browse available movies.
- Search movies by title.
- Filter movies by language and genre.
- Filter movies by release status.
- Discover featured movies.
- View detailed movie information.
- Manage movie metadata and cast information.

### 🏢 Theatre & Show Management
- Browse theatres and their locations.
- View screens and seating arrangements.
- Explore available movie shows.
- Search shows based on movie, city, and date.
- Manage theatre and show information.

### 💺 Seat Selection & Booking
- View available seats for a particular show.
- Dynamic seat pricing.
- Seat locking and expiration management.
- Prevent duplicate seat bookings.
- Concurrent booking protection.
- Booking confirmation and cancellation.
- Booking history and booking details.

### 💳 Payment Management
- Payment initiation.
- Payment status tracking.
- Support for different payment methods.
- Payment success and failure handling.
- Booking and payment status management.

**Note:** The current payment implementation uses a mock payment flow and is not connected to a live payment gateway.

### 🎟️ Ticket Management
- Generate tickets after successful booking.
- Retrieve booking tickets.
- Validate ticket ownership.
- Access ticket information.

---

## 🏗️ Project Architecture

The application follows a client-server architecture.

```text
                 USER
                   |
                   |
          Angular Frontend
             (Angular 17)
                   |
                   | REST API
                   |
          Spring Boot Backend
                   |
          Spring Security
             JWT Authentication
                   |
             Service Layer
                   |
             Repository Layer
                   |
              PostgreSQL
                   |
            Flyway Migrations
```

---

## 📂 Project Structure

```text
movie-ticket-booking-system/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/moviebooking/
│   │   │   │       ├── controller/
│   │   │   │       ├── service/
│   │   │   │       ├── persistence/
│   │   │   │       ├── repository/
│   │   │   │       ├── entity/
│   │   │   │       ├── dto/
│   │   │   │       ├── mapper/
│   │   │   │       ├── security/
│   │   │   │       ├── exception/
│   │   │   │       └── domain/
│   │   │   └── resources/
│   │   │       ├── db/migration/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   ├── assets/
│   │   └── environments/
│   ├── angular.json
│   └── package.json
│
├── .gitignore
└── README.md
```

---

## ⚙️ Getting Started

Follow these instructions to run the application locally.

### Prerequisites

Install the following:

- Java 21
- Maven (or use the included Maven Wrapper)
- Node.js and npm
- Angular CLI 17
- PostgreSQL

### 1. Clone the Repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>

cd movie-ticket-booking-system
```

### 2. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE movie_booking_db;
```

Configure your database connection through environment variables:

```text
DB_URL=jdbc:postgresql://localhost:5432/movie_booking_db
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
```

Configure the JWT secret and token expiration settings through environment variables as well.

Flyway automatically manages database schema creation and versioned migrations when the backend starts.

### 3. Run the Backend

Navigate to the backend directory:

```bash
cd backend
```

Run the application:

**Windows:**

```bash
mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

Backend runs at:

```text
http://localhost:8080
```

### 4. Run the Frontend

Open another terminal and navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the Angular development server:

```bash
ng serve
```

Frontend runs at:

```text
http://localhost:4200
```

---

## 🔐 Authentication

The application uses Spring Security with JWT authentication.

Authentication flow:

1. User registers an account.
2. User logs in using email and password.
3. Backend validates credentials.
4. Backend generates access and refresh tokens.
5. Access token is used to authorize protected API requests.
6. Refresh token is used to obtain a new access token.
7. Logout revokes the relevant tokens.

Protected endpoints enforce authentication and authorization rules.

---

## 🗄️ Database Management

PostgreSQL is used as the primary relational database.

Flyway manages database schema evolution through version-controlled migration scripts.

Migration files are maintained under:

```text
backend/src/main/resources/db/migration/
```

Example:

```text
V1__create_movies_table.sql
V2__create_theatres_table.sql
V3__create_screens_table.sql
V4__create_seats_table.sql
```

Database schema changes are applied through Flyway migrations rather than automatic Hibernate table generation.

---

## 🌐 API Overview

The backend exposes RESTful APIs for the following modules:

| Module | Responsibility |
|---|---|
| Authentication | Registration, login, refresh, logout |
| Users | Profile and user management |
| Movies | Movie listing, search and details |
| Theatres | Theatre and screen information |
| Shows | Movie showtimes and availability |
| Seats | Seat availability and selection |
| Bookings | Booking creation, cancellation and history |
| Payments | Payment initiation and status |
| Tickets | Ticket retrieval and management |

Backend API base URL (local):

```text
http://localhost:8080/api
```

---

## 🚀 Deployment

The application is designed to support separate deployment of its frontend, backend, and database.

Planned deployment architecture:

| Component | Hosting Platform |
|---|---|
| Angular Frontend | Netlify |
| Spring Boot Backend | Render |
| PostgreSQL Database | Render PostgreSQL |

Production configuration uses environment variables to manage database credentials, JWT secrets, and application settings.

Deployment instructions and production URLs will be added here once hosting is completed.

---

## Application Screenshots

### Auth Page
![Login](screenshots/auth/login.png)
![Register](screenshots/auth/signup.png)

### Home Page
![Home Hero](screenshots/home/Home_hero.png)
![Home Movies](screenshots/home/Home_movies.png)
![Home Upcoming Movies](screenshots/home/Home_upcoming_movies.png)
![Home Theatres](screenshots/home/Home_theathres.png)
![Home Footer](screenshots/home/Home_footer.png)

### Movie Details
![Movie](screenshots/movie/movies.png)
![Movie Details](screenshots/movie/movie_details.png)

### Theatres Details
![Theaters](screenshots/theatres/theatres.png)
![Theaters selections](screenshots/theatres/theaters_shows_screens.png)

### Seat Selection
![Seat Selection](screenshots/seats/seats_selections.png)

### Booking
![Booking Details](screenshots/bookings/booking_details.png)
![Booking Details](screenshots/bookings/booking_history.png)

### Payments
![Payments](screenshots/payments/payment_selections.png)
![Payment status](screenshots/payments/payment_status.png)

### Movie Tickets
![Tickets](screenshots/tickets/tickets.png)
![Tickets print](screenshots/tickets/tickets_print.png)

---

## 🔮 Future Enhancements

- Integration with a real payment gateway.
- Email notifications for booking confirmation.
- Automated ticket delivery.
- Advanced movie recommendations.
- Admin dashboard and analytics.
- Automated unit and integration testing.
- Docker-based deployment.
- CI/CD pipeline using GitHub Actions.

---

## 👨‍💻 Author

Developed as a full-stack application to demonstrate practical experience with Java, Spring Boot, PostgreSQL, Angular, REST APIs, authentication, and real-world booking workflows.

---

## 📄 License

This project is currently intended for learning and portfolio demonstration purposes.
