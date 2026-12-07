# ✈️ GIAMS — Gaza International Airport Management System

A Java desktop application that manages the daily work of an airport: people, flights, crews, bookings and reports.
It was built to practise **Object-Oriented Programming** (inheritance, polymorphism, encapsulation),
**custom exceptions** and **file I/O**, and comes with both a **Swing GUI** and a **console menu**.

![Main window](docs/main-window.png)

## Features

- **People management:** register passengers, pilots and flight attendants. Every person gets an auto-generated ID.
- **Flights:** create flights with an auto-generated (`GA-101`) or custom number, a destination and a seat capacity.
- **Crews:** assign a pilot and flight attendants. A flight **cannot start boarding** without a pilot and at least 2 attendants.
- **Bookings:**
  - duplicate bookings are blocked
  - when a flight is full, the passenger is moved to another flight to the same destination, or added to a **waiting list**
- **Flight status workflow:** `Scheduled → Boarding → Departed`, or `Cancelled` before departure. Wrong transitions are rejected.
- **Daily report:** one polymorphic loop over all people, plus flight summaries, statistics and an activity log.
- **Persistence:**
  - `passengers.txt` is loaded at start-up and saved on exit
  - `flights_log.txt` is written on exit

## Screenshots

| People | Daily report |
|---|---|
| ![People tab](docs/people-tab.png) | ![Daily report](docs/daily-report.png) |

## Class design

```mermaid
classDiagram
    Person <|-- Employee
    Person <|-- Passenger
    Employee <|-- Pilot
    Employee <|-- FlightAttendant
    Flight --> "1" Pilot : pilot
    Flight --> "2..*" FlightAttendant : crew
    Flight --> "*" Passenger : passengers
    Flight --> FlightStatus
    AirportSystem --> "*" Flight
    AirportSystem --> "*" Person

    class Person {
        -String id
        -String name
        -String nationality
        -static int idCounter
        +displayInfo()
    }
    class Employee {
        -String jobTitle
        -double salary
        -String shift
        +displayInfo()
    }
    class Pilot {
        -String licenseNumber
        -int flightHours
        -String certificates
        +displayInfo()
    }
    class FlightAttendant {
        -String languages
        -int tripsCount
        +displayInfo()
    }
    class Passenger {
        -String passportNumber
        -String passportExpiryDate
        -String destination
        +displayInfo()
    }
    class Flight {
        -String flightNumber
        -String destination
        -int maxCapacity
        -static int departedTodayCount
        +changeStatus(FlightStatus)
        +addPassenger(Passenger)
    }
    class FlightStatus {
        <<enumeration>>
        SCHEDULED
        BOARDING
        DEPARTED
        CANCELLED
    }
```

**OOP concepts used**

| Concept | Where |
|---|---|
| Encapsulation | All fields are `private`, with getters and setters. `Flight` has no `setStatus()`: the status changes only through `changeStatus()`, which validates the order. |
| Inheritance (2 levels) | `Person → Employee → Pilot / FlightAttendant`, `Person → Passenger`. Every subclass calls `super(...)` and `super.displayInfo()`. |
| Constructor overloading | Every class has a short constructor (auto ID) that delegates to the full one with `this(...)`. |
| Polymorphism | `generateDailyReport()` loops once over a `Person[]` array and calls `displayInfo()`. `instanceof` adds type-specific details. |
| Static members | `Person.idCounter` and `Flight.departedTodayCount`. |
| Custom exceptions | `FlightFullException`, `DuplicatePassengerException`, `InvalidFlightStatusException`. Each one is handled with real recovery logic (alternative flight, waiting list, status kept). |
| File I/O | `Scanner` for reading, `PrintWriter` for writing. Records are separated with `\|`. |

## Project structure

```
src/giams/
├── GIAMS.java              # entry point (GUI, or console with --console)
├── model/                  # Person, Employee, Pilot, FlightAttendant, Passenger, Flight, FlightStatus
├── exceptions/             # the three custom exceptions
├── system/AirportSystem.java  # all business logic, shared by GUI and console
├── console/ConsoleMenu.java   # text menu
└── gui/MainWindow.java        # Swing interface
passengers.txt              # sample passengers loaded at start-up
```

## How to run

Requires **Java 8 or newer** (JDK). No external libraries are needed.

**Windows:** double-click `run.bat`, or from a terminal in the project folder:

```bash
javac -encoding UTF-8 -d out src/giams/*.java src/giams/*/*.java
java -cp out giams.GIAMS             # graphical interface
java -cp out giams.GIAMS --console   # console menu
```

**NetBeans / IntelliJ:** open the folder as a project, set `src` as the source folder, and run `giams.GIAMS`.
Keep the working directory at the project root so that `passengers.txt` is found.

## Project history

This started as my semester project for *Programming Language (2) — COMP 2102* at the
University College of Applied Sciences (UCAS), Gaza. After the course, I completed it with:

- the full status workflow and crew rules
- waiting-list and alternative-flight handling
- the Swing GUI
- the console menu
- saving passengers back to file

## Author

**Ibrahim Albayok** — Cybersecurity Engineering student, UCAS, Gaza.
