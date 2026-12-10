package pawpal;

import java.time.LocalDate;
import java.util.Enumeration;
import java.util.Vector;

/**
 * PawPalCenter represents the pet care center itself. It keeps every owner
 * and every daycare session in the system.
 *
 * DESIGN PATTERN: SINGLETON
 *   There must be exactly one center, shared by the GUI and the BookingService.
 *   - private static PawPalCenter uniqueInstance  (the one and only instance)
 *   - private PawPalCenter()                       (private constructor)
 *   - public static PawPalCenter instance()        (global access point, lazy instantiation)
 *
 * DESIGN PATTERN: ITERATOR
 *   owners() and sessions() return an Enumeration, so clients can walk the
 *   collections without knowing how they are stored.
 */
public class PawPalCenter {

    // SINGLETON: the private reference to the one and only instance.
    private static PawPalCenter uniqueInstance = null;

    private final String name;
    private final Vector<Owner> owners = new Vector<>();
    private final Vector<DaycareSession> sessions = new Vector<>();
    private int nextOwnerId = 1;
    private int nextPetId = 1;
    private int nextSessionId = 1;

    // SINGLETON: private constructor, so no other class can use "new PawPalCenter()".
    private PawPalCenter() {
        this.name = "PawPal Pet Daycare and Grooming Center";
    }

    // SINGLETON: returns the single instance, creating it the first time (lazy instantiation).
    public static synchronized PawPalCenter instance() {
        if (uniqueInstance == null) {
            uniqueInstance = new PawPalCenter();
        }
        return uniqueInstance;
    }

    public String getName() {
        return name;
    }

    // ITERATOR: returns all registered owners.
    public Enumeration<Owner> owners() {
        return owners.elements();
    }

    // ITERATOR: returns all daycare sessions.
    public Enumeration<DaycareSession> sessions() {
        return sessions.elements();
    }

    /** Registers a new owner and gives them a unique ID (BR-01). */
    public Owner registerOwner(String ownerName, String phone) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter the owner's name.");
        }
        Owner owner = new Owner(String.format("OWN-%03d", nextOwnerId++), ownerName.trim(), phone);
        owners.add(owner);
        return owner;
    }

    /** Creates a new daycare session; only one session per date and period is allowed (BR-12). */
    public DaycareSession createSession(LocalDate date, String period, int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("A session must have at least one place.");
        }
        Enumeration<DaycareSession> e = sessions();
        while (e.hasMoreElements()) {
            DaycareSession s = e.nextElement();
            if (s.getDate().equals(date) && s.getPeriod().equals(period)) {
                throw new IllegalArgumentException("There is already a session on " + date
                        + " (" + period.toLowerCase() + ").");
            }
        }
        DaycareSession session = new DaycareSession(String.format("SES-%03d", nextSessionId++), date, period, capacity);
        sessions.add(session);
        return session;
    }

    /** Gives every new pet a unique ID (BR-01). Used by the pet factories' callers. */
    public String nextPetId() {
        return String.format("PET-%03d", nextPetId++);
    }
}
