package notification;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class EventPublisher {

    private final List<BookingObserver> observers =
        new ArrayList<>();

    public void subscribe(BookingObserver observer) {

        Objects.requireNonNull(observer);

        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(BookingObserver observer) {
        observers.remove(observer);
    }

    public void publish(BookingEvent event) {

        for (BookingObserver observer :
                List.copyOf(observers)) {

            observer.update(event);
        }
    }
}
