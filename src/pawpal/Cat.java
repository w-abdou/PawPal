package pawpal;

/** Concrete product created by CatCareFactory. */
public class Cat extends Pet {
    public Cat(String petId, String name, Owner owner) {
        super(petId, name, owner);
    }

    @Override
    public String getSpecies() { return "Cat"; }
}
