package model;

import state.BookingState;
import state.PendingState;

import payment.PaymentReceipt;
import payment.PaymentService;
import pricing.RefundPolicy;

import java.time.LocalDate;
import java.util.Objects;

public final class Booking {

    private final int id;
    private final Guest guest;
    private final Room room;
    private final DateRange dates;

    private final boolean extraBed;
    private final boolean airportPickup;
    private final boolean lateCheckout;
    private final String specialRequests;

    private BookingState state;
    private Money total;
    private PaymentReceipt receipt;
    private Money refund = new Money("0.00");

    Booking(int id, Guest guest, Room room,
            DateRange dates, boolean extraBed,
            boolean airportPickup, boolean lateCheckout,
            String specialRequests) {

        this.id = id;
        this.guest = guest;
        this.room = room;
        this.dates = dates;
        this.extraBed = extraBed;
        this.airportPickup = airportPickup;
        this.lateCheckout = lateCheckout;
        this.specialRequests = specialRequests;
        this.state = new PendingState();
    }

    public int getId() {
        return id;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public DateRange getDates() {
        return dates;
    }

    public long getNights() {
        return dates.nights();
    }

    public boolean hasExtraBed() {
        return extraBed;
    }

    public boolean hasAirportPickup() {
        return airportPickup;
    }

    public boolean hasLateCheckout() {
        return lateCheckout;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public BookingStatus getStatus() {
        return state.getStatus();
    }

    public BookingState getState() {
        return state;
    }

    public boolean blocksDates() {
        return state.blocksDates();
    }

    public void assignTotal(Money total) {

        if (this.total != null) {
            throw new IllegalStateException(
                "Booking price is already fixed"
            );
        }

        this.total = Objects.requireNonNull(total);
    }

    public Money getTotal() {

        if (total == null) {
            throw new IllegalStateException(
                "Booking price has not been calculated"
            );
        }

        return total;
    }

    public PaymentReceipt getReceipt() {
        return receipt;
    }

    public Money getRefund() {
        return refund;
    }

    public void pay(PaymentService payments) {

        BookingState next = state.pay();

        PaymentReceipt result = payments.pay(this);

        this.receipt = result;
        this.state = next;
    }

    public void checkIn(LocalDate today) {

        BookingState next = state.checkIn(this, today);

        room.occupy();

        state = next;
    }

    public void checkOut() {

        BookingState next = state.checkOut();

        room.markDirty();

        state = next;
    }

    public void cancel(
            PaymentService payments,
            RefundPolicy policy,
            LocalDate today) {

        BookingState next = state.cancel();

        if (state.requiresRefund()) {

            Money amount = policy.calculate(this, today);

            payments.refund(receipt, amount);

            refund = amount;
        }

        state = next;
    }

    public void markNoShow(LocalDate today) {
        state = state.markNoShow(this, today);
    }

    @Override
    public String toString() {

        return "Booking #" + id
            + " | Guest: " + guest.getName()
            + " | Room: " + room.getNumber()
            + " | Dates: " + dates
            + " | Status: " + getStatus()
            + " | Total: "
            + (total == null ? "Not calculated" : total);
    }

    public void undoCheckIn() {

        BookingState previous = state.undoCheckIn();

        room.undoOccupy();

        state = previous;
    }

    public void undoCheckOut() {

        BookingState previous = state.undoCheckOut();

        room.undoMarkDirty();

        state = previous;
    }

    public void validateUndoCancellation(
            BookingState previous) {

        if (refund.getAmount().signum() > 0) {
            throw new exception.UndoNotAllowedException(
                "Cannot undo cancellation: refund has already been paid"
            );
        }

        state.undoCancel(previous);
    }

    public void undoCancellation(BookingState previous) {

        validateUndoCancellation(previous);

        state = state.undoCancel(previous);

        refund = new Money("0.00");
    }

}
