# Part C4 and C5 — Design Pattern Justifications

The following sections describe the eight patterns implemented in HotelHub. The small UML diagrams show the pattern participants; the full class diagrams are maintained in `ClassDiagram.puml`. The “without the pattern” snippets are hypothetical alternatives, not code from the current implementation.

## 1. Factory Method — Room Creation

**Problem.** Room records are loaded from `rooms.txt`. Introducing a new room type should not require editing the loader or adding a type-based conditional to it.

**Implementation.** `RoomFactory` is the abstract creator and declares `create(int, RoomStatus)`. `SingleRoomFactory`, `DoubleRoomFactory` and `SuiteRoomFactory` are concrete creators. `Room` is the abstract product; the three corresponding room subclasses are concrete products. `RoomLoader` looks up the creator in an injected map and invokes its factory method. `Main` registers the factories.

```plantuml
@startuml factory_pattern
abstract class RoomFactory <<Creator>>
class SingleRoomFactory <<Concrete Creator>>
class DoubleRoomFactory <<Concrete Creator>>
class SuiteRoomFactory <<Concrete Creator>>
abstract class Room <<Product>>
class SingleRoom
class DoubleRoom
class SuiteRoom
class RoomLoader <<Client>>
RoomLoader --> RoomFactory : registry
RoomFactory <|-- SingleRoomFactory
RoomFactory <|-- DoubleRoomFactory
RoomFactory <|-- SuiteRoomFactory
Room <|-- SingleRoom
Room <|-- DoubleRoom
Room <|-- SuiteRoom
SingleRoomFactory ..> SingleRoom : creates
DoubleRoomFactory ..> DoubleRoom : creates
SuiteRoomFactory ..> SuiteRoom : creates
@enduml
```

**Without the pattern.** The loader might use `if (type.equals("SINGLE")) return new SingleRoom(number, status);` followed by a branch for every other room type.

**Trade-offs.** Separate creators improve extensibility and keep parsing independent of construction. The cost is more classes and a registration step in `Main` for each additional room type. The loader itself does not need to change.

## 2. Builder — Booking Creation

**Problem.** A booking has required fields and several optional extras. A long constructor at every call site would be difficult to read and easy to misuse.

**Implementation.** `BookingBuilder` is the builder and `Booking` is the product. Fluent methods configure the guest, room, dates and extras. `build()` checks the ID and required fields, while the immutable `DateRange` validates the date ordering. `BookingService` checks availability and assigns the final price before saving the booking.

```plantuml
@startuml builder_pattern
class BookingBuilder <<Builder>> {
  +guest(guest : Guest) : BookingBuilder
  +room(room : Room) : BookingBuilder
  +dates(dates : DateRange) : BookingBuilder
  +extraBed(value : boolean) : BookingBuilder
  +build() : Booking
}
class Booking <<Product>>
class DateRange <<Value Object>>
class BookingService <<Client>>
BookingService ..> BookingBuilder : build()
BookingBuilder ..> Booking : creates
BookingBuilder --> DateRange
Booking --> DateRange
@enduml
```

**Without the pattern.** A caller might have to use `new Booking(id, guest, room, dates, true, false, true, "")`, where the meanings of the Boolean arguments are not obvious.

**Trade-offs.** Named builder methods improve readability and centralize required-field validation. An additional class is needed, and the builder is mutable during construction. Availability checks remain in the service because they require access to other bookings.

## 3. Strategy — Pricing and Refund Policies

**Problem.** Pricing rules must be interchangeable at runtime, and refunds follow different rules for GOLD and other memberships.

**Implementation.** `PricingPolicy` is the pricing strategy interface. `StandardPricing` and `RamadanPricing` implement it. `PricingService` holds the active policy and provides `setPolicy()`. The final price is assigned once in `Booking`, so changing the active policy affects new bookings only. `RefundPolicy` is a separate strategy interface; `StandardRefundPolicy` uses the cancellation date and `GoldRefundPolicy` returns the entire booking total. `BookingService` selects the refund strategy from an injected membership map and passes it to `Booking.cancel()`.

```plantuml
@startuml strategy_pattern
interface PricingPolicy <<Strategy>>
class StandardPricing
class RamadanPricing
class PricingService <<Context>>
PricingService --> PricingPolicy : active policy
PricingPolicy <|.. StandardPricing
PricingPolicy <|.. RamadanPricing
interface RefundPolicy <<Strategy>>
class StandardRefundPolicy
class GoldRefundPolicy
class BookingService <<Policy selector>>
class Booking <<Refund strategy user>>
BookingService --> RefundPolicy : membership map
Booking ..> RefundPolicy : calculate()
RefundPolicy <|.. StandardRefundPolicy
RefundPolicy <|.. GoldRefundPolicy
@enduml
```

**Without the pattern.** A single pricing method could contain `if (ramadanActive) { ... } else { ... }` and a cancellation method could contain separate membership branches with refund formulas.

**Trade-offs.** Strategies separate policy algorithms and make them individually testable. Runtime selection and configuration introduce additional objects and wiring. Existing booking prices must remain fixed independently of the strategy currently in use.

## 4. Decorator — Optional Extras

**Problem.** Extra bed, airport pickup and late checkout can be combined. Creating a subclass for every combination would duplicate pricing logic.

**Implementation.** `PriceCalculator` is the component interface, `BasePriceCalculator` is the concrete component, and `ExtraDecorator` is the abstract decorator that stores a wrapped calculator. `ExtraBedDecorator`, `AirportPickupDecorator` and `LateCheckoutDecorator` add their own charges. `PricingService` builds the wrapper chain using the selected extras before applying the pricing policy and VAT.

```plantuml
@startuml decorator_pattern
interface PriceCalculator <<Component>>
class BasePriceCalculator <<Concrete Component>>
abstract class ExtraDecorator <<Decorator>>
class ExtraBedDecorator
class AirportPickupDecorator
class LateCheckoutDecorator
class PricingService <<Client>>
PriceCalculator <|.. BasePriceCalculator
PriceCalculator <|.. ExtraDecorator
ExtraDecorator --> PriceCalculator : wrapped
ExtraDecorator <|-- ExtraBedDecorator
ExtraDecorator <|-- AirportPickupDecorator
ExtraDecorator <|-- LateCheckoutDecorator
PricingService ..> PriceCalculator
@enduml
```

**Without the pattern.** One calculator might contain `if (extraBed) subtotal = subtotal.add(bedCharge);` and separate calculations for every other extra directly inside the same method.

**Trade-offs.** Decorators isolate the individual charges and can be combined without changing room classes. The wrapper chain adds objects, and the current `PricingService` still needs to select the relevant decorator when an extra is introduced. All current extras are additive, so their order does not change the subtotal.

## 5. Adapter — Third-party Payments

**Problem.** The two supplied payment SDKs have incompatible APIs, amount representations and failure mechanisms. The booking system must not depend on their error codes or SDK-specific exceptions.

**Implementation.** `PaymentGateway` is the target interface. `PayFastAdapter` adapts `PayFastClient` by converting amounts into cents and translating result codes. `GlobalPayAdapter` adapts `GlobalPayGateway` by passing `BigDecimal` amounts and translating SDK exceptions into `PaymentException`. `PaymentService` calls the common interface. `PaymentReceipt` retains the original gateway so refunds use the provider that processed the payment.

```plantuml
@startuml adapter_pattern
interface PaymentGateway <<Target>>
class PayFastAdapter <<Adapter>>
class GlobalPayAdapter <<Adapter>>
class PayFastClient <<Adaptee>>
class GlobalPayGateway <<Adaptee>>
class PaymentService <<Client>>
class PaymentReceipt
PaymentService --> PaymentGateway
PaymentGateway <|.. PayFastAdapter
PaymentGateway <|.. GlobalPayAdapter
PayFastAdapter --> PayFastClient
GlobalPayAdapter --> GlobalPayGateway
PaymentReceipt --> PaymentGateway : original provider
@enduml
```

**Without the pattern.** A payment method might branch on the provider and call `makeTxn()` or `charge()` directly, mixing SDK conversion and error handling with booking logic.

**Trade-offs.** Adapters isolate SDK dependencies and simplify provider switching. Each provider requires a separate adapter, and differences in SDK capabilities must be handled explicitly. The PayFast receipt reference is generated locally because that SDK returns a result code rather than a transaction ID.

## 6. State — Booking Lifecycle

**Problem.** Legal booking actions depend on the current state. A booking must not check in before payment, cancel after check-in, or perform other invalid transitions.

**Implementation.** `Booking` is the context and delegates transition decisions to `BookingState`. `AbstractBookingState` supplies default rejection behavior. `PendingState`, `ConfirmedState`, `CheckedInState`, `CheckedOutState`, `CancelledState` and `NoShowState` implement the permitted behavior. `ConfirmedState` checks the check-in and no-show dates. `Booking` coordinates payment and room operations before committing the next state; `BookingService` publishes successful transitions.

```plantuml
@startuml state_pattern
class Booking <<Context>>
interface BookingState <<State>>
abstract class AbstractBookingState
class PendingState
class ConfirmedState
class CheckedInState
class CheckedOutState
class CancelledState
class NoShowState
Booking --> BookingState : current state
BookingState <|.. AbstractBookingState
AbstractBookingState <|-- PendingState
AbstractBookingState <|-- ConfirmedState
AbstractBookingState <|-- CheckedInState
AbstractBookingState <|-- CheckedOutState
AbstractBookingState <|-- CancelledState
AbstractBookingState <|-- NoShowState
@enduml
```

**Without the pattern.** Every action could contain a status check such as `if (status != BookingStatus.CONFIRMED) throw ...;`, repeating lifecycle conditions across the booking code.

**Trade-offs.** State-specific behavior is localized and invalid actions are consistently rejected. More classes and careful coordination of state changes, room status, refunds and undo operations are required. The enum is used to report status rather than to dispatch transitions.

## 7. Observer — Booking Notifications

**Problem.** A booking transition must notify multiple independent consumers without coupling the booking to concrete notification classes.

**Implementation.** `EventPublisher` is the subject and `BookingObserver` is the observer interface. `EmailObserver`, `SmsObserver`, `HousekeepingObserver` and `AuditObserver` are concrete observers. `BookingService` publishes a `BookingEvent` after a successful operation. SMS is printed only if the guest has a phone; a checkout event triggers a cleaning task; the audit observer records the transition. `Main` registers the listeners. Email and SMS are console simulations.

```plantuml
@startuml observer_pattern
class BookingService <<Event source>>
class EventPublisher <<Subject>>
interface BookingObserver <<Observer>>
class BookingEvent
class EmailObserver
class SmsObserver
class HousekeepingObserver
class AuditObserver
BookingService --> EventPublisher
EventPublisher "1" o-- "0..*" BookingObserver
EventPublisher ..> BookingEvent
BookingObserver <|.. EmailObserver
BookingObserver <|.. SmsObserver
BookingObserver <|.. HousekeepingObserver
BookingObserver <|.. AuditObserver
@enduml
```

**Without the pattern.** Booking operations might directly invoke email, SMS, cleaning and audit services after every transition, duplicating notification logic and increasing coupling.

**Trade-offs.** Listeners are independent and can be registered without changing the booking class. Synchronous publishing makes execution straightforward but means a listener failure can interrupt later listeners; there is no asynchronous delivery or retry mechanism in this in-memory project.

## 8. Command — Receptionist Undo and Redo

**Problem.** Receptionists need to reverse mistakes and redo operations, while preserving business constraints such as irreversible paid refunds.

**Implementation.** `Command` declares `execute()` and `undo()`. `CreateBookingCommand`, `CheckInCommand`, `CheckOutCommand` and `CancelBookingCommand` are concrete commands. `CommandHistory` is the invoker and stores successful commands in undo and redo deques. `BookingService` is the primary receiver; checkout undo also uses `HousekeepingService`. `ConsoleMenu` creates commands. The history records execution, undo and redo in `AuditLog`. A refunded cancellation cannot be undone; an undone checkout restores the room and removes the pending cleaning task.

```plantuml
@startuml command_pattern
class ConsoleMenu <<Client>>
class CommandHistory <<Invoker>>
interface Command <<Command>>
class CreateBookingCommand
class CheckInCommand
class CheckOutCommand
class CancelBookingCommand
class BookingService <<Receiver>>
class HousekeepingService <<Receiver>>
class AuditLog
ConsoleMenu --> CommandHistory
CommandHistory o-- Command : undo/redo stacks
CommandHistory --> AuditLog
Command <|.. CreateBookingCommand
Command <|.. CheckInCommand
Command <|.. CheckOutCommand
Command <|.. CancelBookingCommand
CreateBookingCommand --> BookingService
CheckInCommand --> BookingService
CheckOutCommand --> BookingService
CancelBookingCommand --> BookingService
CheckOutCommand --> HousekeepingService
@enduml
```

**Without the pattern.** The console could invoke `bookingService.checkOut(id)` directly and maintain a separate collection of action names and manually written reversal branches.

**Trade-offs.** Commands encapsulate reversible operations, enable multi-level history and support audit logging. They require additional classes and explicit inverse operations. Undo is deliberately refused if a refund has already been paid, a booking creation is no longer unpaid and pending, or the checkout cleaning task is already completed. Payment and no-show are not among the four required reversible commands.
