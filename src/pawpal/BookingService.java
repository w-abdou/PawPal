package pawpal;

import java.time.LocalDate;

/**
 * DESIGN PATTERN: FACADE
 *   The GUI talks only to this class. It hides the PawPalCenter, the factories,
 *   the sessions and the bookings behind a few simple methods, and it checks
 *   every business rule BEFORE anything is changed, so invalid or unsafe
 *   operations can never reach the data.
 *
 *   Facade methods: registerOwner, addPet, recordVaccination, createSession,
 *                   bookSession, cancelBooking, watchSession, groomingFor
 */
public class BookingService {

    private final PawPalCenter center = PawPalCenter.instance();   // SINGLETON in use

    public Owner registerOwner(String name, String phone) {
        return center.registerOwner(name, phone);
    }

    /** Uses the ABSTRACT FACTORY: the right factory creates the right kind of pet. */
    public Pet addPet(Owner owner, String name, String species) {
        if (owner == null) throw new IllegalArgumentException("Please choose an owner first.");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Please enter the pet's name.");
        Pet pet = factoryFor(species).createPet(center.nextPetId(), name.trim(), owner);
        owner.addPet(pet);
        return pet;
    }

    /** Returns the grooming service for a pet's species, made by its factory. */
    public GroomingService groomingFor(Pet pet) {
        return factoryFor(pet.getSpecies()).createGroomingService();
    }

    public void recordVaccination(Pet pet, LocalDate expiry) {
        if (pet == null) throw new IllegalArgumentException("Please choose a pet first.");
        if (expiry.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("The expiry date cannot be in the past.");
        }
        pet.recordVaccination(expiry);
    }

    public DaycareSession createSession(LocalDate date, String period, int capacity) {
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("A session cannot be created in the past.");
        }
        return center.createSession(date, period, capacity);
    }

    /**
     * Books a pet into a session. Every rule is checked first; if one fails,
     * the reason is reported in plain words and nothing is changed.
     */
    public Booking bookSession(Owner owner, Pet pet, DaycareSession session) {
        if (owner == null || pet == null || session == null) {
            throw new IllegalArgumentException("Please choose an owner, a pet and a session.");
        }
        if (!owner.owns(pet)) {                                    // BR-08
            throw new IllegalArgumentException(pet.getName() + " does not belong to " + owner.getName() + ".");
        }
        if (session.getDate().isBefore(LocalDate.now())) {         // BR-09
            throw new IllegalArgumentException("This session has already taken place.");
        }
        if (!pet.isVaccinatedOn(session.getDate())) {              // BR-04
            throw new IllegalArgumentException(pet.getName() + " has no valid vaccination on " + session.getDate() + ".");
        }
        if (session.hasActiveBookingFor(pet)) {                    // BR-07
            throw new IllegalArgumentException(pet.getName() + " is already booked into this session.");
        }
        if (session.isFull()) {                                    // BR-06
            throw new IllegalArgumentException("This session is full. Use \"Notify me\" to hear when a place frees up.");
        }
        Booking booking = new Booking(pet, session);
        session.addBooking(booking);
        return booking;
    }

    /** Cancels a booking and notifies the owners watching that session (BR-10). */
    public void cancelBooking(Owner owner, Booking booking) {
        if (booking == null || !booking.isActive()) {
            throw new IllegalArgumentException("Please choose an active booking.");
        }
        if (owner == null || !owner.owns(booking.getPet())) {      // BR-08
            throw new IllegalArgumentException("Only the pet's owner can cancel this booking.");
        }
        booking.cancel();
        booking.getSession().notifyObservers();                    // OBSERVER: tell the watchers
    }

    /** The owner starts watching a full session (OBSERVER: attach). */
    public void watchSession(Owner owner, DaycareSession session) {
        if (owner == null || session == null) throw new IllegalArgumentException("Please choose an owner and a session.");
        if (!session.isFull()) throw new IllegalArgumentException("This session still has free places, so you can book it now.");
        session.addObserver(owner);
    }

    private PetCareFactory factoryFor(String species) {
        if ("Dog".equals(species)) return new DogCareFactory();
        if ("Cat".equals(species)) return new CatCareFactory();
        throw new IllegalArgumentException("PawPal only accepts dogs and cats.");   // BR-03
    }
}
