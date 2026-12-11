# HotelHub - Final Project

Advanced Software Engineering
An-Najah National University

## Project Overview

HotelHub is a Java-based hotel booking and management system.
The project redesigns the provided legacy system using
object-oriented programming, SOLID principles, and design patterns.

## Requirements

- Java JDK 17 or higher.
- Git Bash or a compatible terminal.
- No external database is required.

## Main Features

- Room management and availability checking.
- Guest registration and membership levels.
- Booking creation and optional extras.
- Standard and Ramadan pricing policies.
- PayFast and GlobalPay payment providers.
- Cancellation and refund management.
- Booking lifecycle management.
- Email and SMS notification simulation.
- Housekeeping task management.
- Monthly occupancy and revenue reports.
- Audit logging.
- Multi-level undo and redo.

## Project Structure

- legacy-hotel/ : Original legacy system.
- payment-sdk/ : Provided third-party payment libraries.
- hotelhub-new/src/ : Redesigned Java application.
- hotelhub-new/test/ : Additional business rule tests.
- docs/ : Project design and documentation.
- rooms.txt : Room configuration file.

## Build and Run

Open a terminal in the project root directory.

Compile the application:

    javac --release 17 -d out $(find hotelhub-new/src payment-sdk/src -name "*.java")

Run the application:

    java -cp out ui.Main

## Console Menu

1. Receptionist
2. Housekeeping
3. Manager
4. Run acceptance scenarios
0. Exit

## Fixed Date Demonstration

The application supports an injected Clock for testing
date-dependent business rules.

    java -cp out ui.Main 2026-03-10

## Payment Configuration

PayFast is the default payment provider.

To start with GlobalPay:

    HOTELHUB_PAYMENT=GLOBALPAY java -cp out ui.Main

The manager can also change the payment provider at runtime.

## Design Patterns

| Pattern | Purpose |
|---|---|
| Factory Method | Room creation |
| Builder | Booking creation |
| Strategy | Pricing and refund policies |
| Decorator | Optional booking extras |
| Adapter | Third-party payment integration |
| State | Booking lifecycle |
| Observer | Notifications and audit logging |
| Command | Receptionist actions with undo and redo |

## Acceptance Scenarios

Run the application and select option 4.

The 24 required acceptance scenarios were executed
successfully.

- Total: 24
- Passed: 24
- Failed: 0

## Additional Tests

After compiling the application, run:

    javac --release 17 -cp out -d out hotelhub-new/test/ExtraScenarios.java
    java -cp out ExtraScenarios

- Total: 8
- Passed: 8
- Failed: 0

## Documentation

- docs/Part-A-Legacy-Analysis.md
- docs/ClassDiagram.puml
- docs/Pattern-Justifications.md

## Implementation Notes

The application uses in-memory repositories.
Data is not retained after the application exits.

Email and SMS notifications are simulated through console output.

The original legacy code and third-party payment SDK
are preserved without modification.

Monthly report revenue and refunds are grouped by
the booking check-in month.
