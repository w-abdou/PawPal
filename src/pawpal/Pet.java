package pawpal;

import java.time.LocalDate;

/**
 * Abstract product of the Abstract Factory (Dog and Cat are the concrete products).
 * A pet belongs to exactly one owner and may have a vaccination expiry date.
 */
public abstract class Pet {

    private final String petId;
    private final String name;
    private final Owner owner;
    private LocalDate vaccinationExpiry;   // null = no vaccination recorded

    protected Pet(String petId, String name, Owner owner) {
        this.petId = petId;
        this.name = name;
        this.owner = owner;
    }

    public abstract String getSpecies();

    public String getPetId() { return petId; }
    public String getName() { return name; }
    public Owner getOwner() { return owner; }
    public LocalDate getVaccinationExpiry() { return vaccinationExpiry; }

    public void recordVaccination(LocalDate expiry) {
        this.vaccinationExpiry = expiry;
    }

    /** True if the vaccination is still valid on the given date (BR-04). */
    public boolean isVaccinatedOn(LocalDate date) {
        return vaccinationExpiry != null && !vaccinationExpiry.isBefore(date);
    }

    @Override
    public String toString() {
        return name + " (" + getSpecies() + ", " + petId + ")";
    }
}
