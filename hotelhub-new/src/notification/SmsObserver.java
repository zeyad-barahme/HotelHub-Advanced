package notification;

public final class SmsObserver
        implements BookingObserver {

    @Override
    public void update(BookingEvent event) {

        if (event.booking().getGuest().hasPhone()) {

            System.out.println(
                "[SMS] To: "
                + event.booking().getGuest().getPhone()
                + " | " + event.description()
            );
        }
    }
}
