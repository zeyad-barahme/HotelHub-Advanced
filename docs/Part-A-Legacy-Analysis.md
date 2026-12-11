
# Part A - Legacy System Analysis

## 1. Introduction

The legacy HotelHub system has several design problems that make it difficult to maintain, test, and extend. This analysis identifies 15 problems, covering all five SOLID principles and additional code smells.

## 2. Identified Design Problems

| # | File / Method | Problem | Principle or Smell | Consequence |
|---|---|---|---|---|
| 1 | HotelManager.java / Class | The class handles bookings, pricing, persistence, notifications, housekeeping, and reporting. | SRP - God Class | Changes in one responsibility may affect unrelated features. |
| 2 | HotelManager.java / bookRoom() | A switch statement is used to calculate charges for different room types. | OCP | Adding a new room type requires modifying existing booking logic. |
| 3 | MaintenanceRoom.java / getPrice(), setPrice() | MaintenanceRoom overrides normal Room operations by throwing exceptions. | LSP | MaintenanceRoom cannot safely replace Room in operations that require pricing. |
| 4 | HousekeepingStaff.java / Class | HousekeepingStaff implements booking, cancellation, reporting, and promotional methods that it does not need. | ISP | Unnecessary methods are implemented as empty methods or throw exceptions. |
| 5 | HotelManager.java / Fields | HotelManager directly creates MySqlDatabase and EmailSender objects. | DIP | The class is tightly coupled to concrete implementations and is difficult to test. |
| 6 | HotelManager.java / bookRoom(), cancelBooking() | Monetary values are calculated using double. | Floating-Point Precision | Calculations can produce inaccurate monetary values. |
| 7 | HotelManager.java / bookings | Booking information is stored as comma-separated strings. | Primitive Obsession | Data is difficult to validate and maintain, and commas in guest names can break parsing. |
| 8 | Room.java / type | Room types are represented using unrestricted strings. | Primitive Obsession | Invalid room types and spelling mistakes are possible. |
| 9 | HotelManager.java / bookRoom() | Prices, discounts, and tax rates are hard-coded inside the method. | Magic Numbers | Pricing rules are difficult to understand and modify. |
| 10 | Room.java / clean | The clean field is public and mutable. | Poor Encapsulation | Other classes can change the cleaning status without validation. |
| 11 | HotelManager.java / isBooked() | Bookings are checked using only the room number, without reservation dates. | Incorrect Business Logic | Non-overlapping bookings for the same room are incorrectly rejected. |
| 12 | HotelManager.java / bookRoom() | LocalDate.now() is called directly to determine the summer season. | Poor Testability | Date-dependent behavior is difficult to test and uses the current date instead of the check-in date. |
| 13 | HotelManager.java / bookRoom(), cancelBooking() | Guest membership is determined using the VIP prefix in the guest name. | Poor Domain Modeling | Guest identity is mixed with membership information. |
| 14 | HotelManager.java / cancelBooking() | Refunds are calculated based on the number of booked nights instead of the cancellation date. | Incorrect Business Logic | Guests may receive incorrect refund amounts. |
| 15 | HotelManager.java / bookRoom() | Guest email addresses are not validated. | Missing Validation | Invalid email addresses can be stored and used for notifications. |

## 3. SOLID Principles Coverage

- Single Responsibility Principle (SRP): Problem 1.
- Open/Closed Principle (OCP): Problem 2.
- Liskov Substitution Principle (LSP): Problem 3.
- Interface Segregation Principle (ISP): Problem 4.
- Dependency Inversion Principle (DIP): Problem 5.

## 4. Legacy System Execution

The legacy system was successfully compiled and executed using Java 17.

The execution demonstrated several issues, including:

- Floating-point precision errors.
- Room availability is checked without reservation dates.
- Direct coupling between booking operations and notifications.
- Membership information stored inside guest names.

## 5. Before and After Code Examples

### Example 1 - Open/Closed Principle

**Before: HotelManager.java**

```java
double total = room.getPrice() * nights;
switch (roomType) {
    case "SINGLE":
        break;
    case "DOUBLE":
        total = total + 10 * nights;
        break;
    case "SUITE":
        total = total + 30 * nights;
        total = total + 25;
        break;
}
```

The legacy system calculates room charges using a switch statement.
Adding a new room type requires modifying the existing method.

**After: DoubleRoom.java**

```java
@Override
public BigDecimal calculateCharge(long nights) {
    return RATE.add(BREAKFAST)
        .multiply(BigDecimal.valueOf(nights));
}
```

**After: BasePriceCalculator.java**

```java
@Override
public BigDecimal calculate(Booking booking) {
    return booking.getRoom()
        .calculateCharge(booking.getNights());
}
```

Each room type calculates its own charges through polymorphism.
New room types can be introduced without modifying the base
price calculator.

### Example 2 - Dependency Inversion Principle

**Before: HotelManager.java**

```java
private MySqlDatabase db = new MySqlDatabase();
private EmailSender email = new EmailSender();
```

HotelManager directly creates concrete infrastructure objects.
This creates tight coupling and makes testing difficult.

**After: BookingService.java (constructor excerpt)**

```java
public BookingService(
        BookingRepository bookings,
        RoomRepository rooms,
        PricingService pricing,
        PaymentService payments,
        EventPublisher events,
        Map<Membership, RefundPolicy> refundPolicies,
        Clock clock) {

    this.bookings = Objects.requireNonNull(bookings);
    this.rooms = Objects.requireNonNull(rooms);
    this.pricing = Objects.requireNonNull(pricing);
    this.payments = Objects.requireNonNull(payments);
    this.events = Objects.requireNonNull(events);
    this.refundPolicies = Map.copyOf(refundPolicies);
    this.clock = Objects.requireNonNull(clock);
}
```

Dependencies are supplied through constructor injection.
Repository interfaces separate the booking logic from the
storage implementation. Concrete infrastructure objects
are assembled in Main, the composition root.

### Example 3 - Booking Date Validation

**Before: HotelManager.java**

```java
private boolean isBooked(int roomNumber) {
    for (String row : bookings.values()) {
        if (Integer.parseInt(
                row.split(",")[2]) == roomNumber)
            return true;
    }
    return false;
}
```

The legacy method checks only the room number.
It cannot distinguish overlapping reservations
from reservations on different dates.

**After: DateRange.java**

```java
public boolean overlaps(DateRange other) {
    return checkIn.isBefore(other.checkOut)
        && other.checkIn.isBefore(checkOut);
}
```

**After: BookingService.java (excerpt)**

```java
if (sameRoom
        && existing.blocksDates()
        && existing.getDates().overlaps(
            booking.getDates())) {

    throw new RoomNotAvailableException(
        "Room " + room.getNumber()
        + " is not available for these dates"
    );
}
```

The redesigned system rejects overlapping reservations
while allowing a new reservation to start on the previous
reservation's check-out date. Acceptance scenarios L1
and L2 both passed.

## 6. Conclusion

The legacy system suffers from tight coupling, poor encapsulation, multiple responsibilities, and limited extensibility. The redesigned HotelHub system addresses these problems using SOLID principles, design patterns, dependency injection, and a structured object-oriented domain model.
