package pawpal;

/** Concrete product created by CatCareFactory. */
public class CatGrooming implements GroomingService {
    @Override
    public String getDescription() { return "Cat grooming: brushing, de-shedding and nail trim"; }
}
