package pawpal;

/** Concrete product created by DogCareFactory. */
public class DogGrooming implements GroomingService {
    @Override
    public String getDescription() { return "Dog grooming: bath, haircut and nail trim"; }
}
