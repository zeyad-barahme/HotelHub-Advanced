package notification;

public final class EmailObserver
        implements BookingObserver {

    @Override
    public void update(BookingEvent event) {

        System.out.println(
            "[EMAIL] To: "
            + event.booking().getGuest()
                .getEmail().getValue()
            + " | " + event.description()
        );
    }
}
