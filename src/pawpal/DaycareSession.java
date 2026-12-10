package pawpal;

import java.time.LocalDate;
import java.util.Enumeration;
import java.util.Vector;

/**
 * A morning or afternoon daycare session with a limited number of places.
 *
 * DESIGN PATTERN: OBSERVER (Concrete Subject)
 *   Owners who want a place in a full session are kept in the observers list.
 *   When a booking is cancelled, notifyObservers() tells all of them.
 *
 * DESIGN PATTERN: ITERATOR
 *   bookings() returns an Enumeration of this session's bookings.
 */
public class DaycareSession implements Subject {

    private final String sessionId;
    private final LocalDate date;
    private final String period;      // "Morning" or "Afternoon"
    private final int capacity;
    private final Vector<Booking> bookings = new Vector<>();
    private final Vector<SessionObserver> observers = new Vector<>();

    public DaycareSession(String sessionId, LocalDate date, String period, int capacity) {
        this.sessionId = sessionId;
        this.date = date;
        this.period = period;
        this.capacity = capacity;
    }

    public String getSessionId() { return sessionId; }
    public LocalDate getDate() { return date; }
    public String getPeriod() { return period; }
    public int getCapacity() { return capacity; }

    // ITERATOR: returns all bookings of this session (active and cancelled).
    public Enumeration<Booking> bookings() {
        return bookings.elements();
    }

    /** Number of active bookings. */
    public int activeCount() {
        int count = 0;
        Enumeration<Booking> e = bookings();
        while (e.hasMoreElements()) {
            if (e.nextElement().isActive()) count++;
        }
        return count;
    }

    public int freePlaces() {
        return capacity - activeCount();
    }

    public boolean isFull() {
        return freePlaces() <= 0;
    }

    /** True if this pet already has an active booking in this session (BR-07). */
    public boolean hasActiveBookingFor(Pet pet) {
        Enumeration<Booking> e = bookings();
        while (e.hasMoreElements()) {
            Booking b = e.nextElement();
            if (b.isActive() && b.getPet() == pet) return true;
        }
        return false;
    }

    /** Package-private: only BookingService adds bookings, after all checks pass. */
    void addBooking(Booking booking) {
        bookings.add(booking);
    }

    /** Availability text shown in words, not colour alone (accessibility). */
    public String availability() {
        return isFull() ? "Full" : "Available (" + freePlaces() + " of " + capacity + " free)";
    }

    // ---- OBSERVER: Subject methods ----

    @Override
    public void addObserver(SessionObserver observer) {
        if (!observers.contains(observer)) observers.add(observer);
    }

    @Override
    public void removeObserver(SessionObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (SessionObserver o : observers) {
            o.update(this, freePlaces());   // PUSH: send the data with the notification
        }
    }

    @Override
    public String toString() {
        return period + " session " + date;
    }
}
