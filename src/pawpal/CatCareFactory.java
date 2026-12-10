package pawpal;

/** DESIGN PATTERN: ABSTRACT FACTORY (Concrete Factory for cats). */
public class CatCareFactory implements PetCareFactory {
    @Override
    public Pet createPet(String petId, String name, Owner owner) { return new Cat(petId, name, owner); }

    @Override
    public GroomingService createGroomingService() { return new CatGrooming(); }
}
