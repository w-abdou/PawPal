package pawpal;

/** DESIGN PATTERN: ABSTRACT FACTORY (Concrete Factory for dogs). */
public class DogCareFactory implements PetCareFactory {
    @Override
    public Pet createPet(String petId, String name, Owner owner) { return new Dog(petId, name, owner); }

    @Override
    public GroomingService createGroomingService() { return new DogGrooming(); }
}
