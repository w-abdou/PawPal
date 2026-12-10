package pawpal;

/** Concrete product created by DogCareFactory. */
public class Dog extends Pet {
    public Dog(String petId, String name, Owner owner) {
        super(petId, name, owner);
    }

    @Override
    public String getSpecies() { return "Dog"; }
}
