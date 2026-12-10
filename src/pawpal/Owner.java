package pawpal;

import java.util.Enumeration;
import java.util.Vector;

/**
 * A registered pet owner.
 *
 * DESIGN PATTERN: OBSERVER (Concrete Observer)
 *   An owner can watch a full DaycareSession. When a place becomes free,
 *   the session calls update(...) on every watching owner.
 *
 * DESIGN PATTERN: ITERATOR
 *   pets() and notifications() return an Enumeration.
 */
public class Owner implements SessionObserver {

    private final String ownerId;
    private final String name;
    private final String phone;
    private final Vector<Pet> pets = new Vector<>();
    private final Vector<String> notifications = new Vector<>();

    public Owner(String ownerId, String name, String phone) {
        this.ownerId = ownerId;
        this.name = name;
        this.phone = phone;
    }

    public String getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    /** Adds a pet to this owner. A pet belongs to exactly one owner (BR-02). */
    public void addPet(Pet pet) {
        pets.add(pet);
    }

    public boolean owns(Pet pet) {
        return pets.contains(pet);
    }

    // ITERATOR: returns this owner's pets.
    public Enumeration<Pet> pets() {
        return pets.elements();
    }

    // ITERATOR: returns the notifications this owner has received.
    public Enumeration<String> notifications() {
        return notifications.elements();
    }

    /**
     * OBSERVER: update() method called by the subject (DaycareSession).
     * PUSH model: the session sends the data the owner needs (which session,
     * how many places are free), so the owner does not have to ask for it.
     */
    @Override
    public void update(DaycareSession session, int freePlaces) {
        notifications.add("A place is free in " + session + " (" + freePlaces + " free).");
    }

    @Override
    public String toString() {
        return name + " (" + ownerId + ")";
    }
}
