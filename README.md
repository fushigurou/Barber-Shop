# BarberShop – Appointment Agenda for Android

A native Android application that helps a barber manage daily appointments.
It is written in **Java**, with **XML** layouts, and uses a **PHP** REST-style backend with a **MySQL** database.

> University mini-project – Computer Systems Development, Institut Supérieur des Études Technologiques (ISET) de Kairouan.

## University Specifications

| Requirement | How the application meets it |
|---|---|
| Login screen | Phone number and password |
| Registration screen | Full name, phone number and password |
| List of items | The barber’s appointments |
| Add, edit, delete | Full CRUD on appointments |
| Database | MySQL (more than the two tables required) |

## Features

- Register and log in with a phone number and password.
- Add, view, edit and delete appointments.
- Price and duration fill in automatically from the chosen service.
- Booked time slots cannot overlap.
- Mark appointments as `scheduled` or `done`.
- Each barber sees only their own appointments.

## Technology Stack

- **Android:** Java, XML (Material Design 3), Volley
- **Backend:** PHP
- **Database:** MySQL

## Architecture

```
Android app (Java + XML)  <-- HTTP / JSON -->  PHP API  <-- PDO -->  MySQL
```

The app never connects to the database directly. This keeps the database credentials on the server and puts the validation rules in one trusted place.

## Screens

1. **Login**
2. **Register**
3. **Home** – appointment list and “+ New appointment” button
4. **Appointment details** – Edit and Delete buttons
5. **Appointment form** – shared by New and Edit (Edit adds the status field)

## Database Design

| Table | Columns |
|---|---|
| `users` | `id`, `full_name`, `phone` (unique), `password` (hashed) |
| `services` | `id`, `name`, `price`, `duration_min` |
| `appointments` | `id`, `user_id`, `service_id`, `client_name`, `client_phone`, `price`, `duration_min`, `start_time`, `status` |

Price and duration are **copied** into each appointment, so changing a service later does not rewrite past bookings. Money is stored as `DECIMAL`, never `FLOAT`.

## Prerequisites

- Android Studio
- XAMPP (Apache and MySQL)

## Author

**Saif Eddine Ben Salem** – Information Technology student, Computer Systems Development.
