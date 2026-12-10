package pawpal;

/**
 * A booking links one pet to one daycare session.
 * A cancelled booking is kept (for history) but no longer counts as a place.
 */
public class Booking {

    private final Pet pet;
    private final DaycareSession session;
    private boolean active = true;

    public Booking(Pet pet, DaycareSession session) {
        this.pet = pet;
        this.session = session;
    }

    public Pet getPet() { return pet; }
    public DaycareSession getSession() { return session; }
    public boolean isActive() { return active; }

    /** Package-private: only BookingService cancels bookings. */
    void cancel() {
        active = false;
    }

    @Override
    public String toString() {
        return pet.getName() + " - " + session + (active ? "" : " (cancelled)");
    }
}
