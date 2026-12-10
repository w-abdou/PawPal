package pawpal;

/**
 * DESIGN PATTERN: ABSTRACT FACTORY WITH FACTORY METHODS (Abstract Factory)
 *   Creates a family of related objects (a pet and its grooming service)
 *   for one species, without the client naming the concrete classes.
 *
 *   Factory methods required by the pattern:
 *     createPet(...)             - creates the species' Pet (Dog or Cat)
 *     createGroomingService()    - creates the species' GroomingService
 *
 *   To support a new species (e.g. rabbits), add a RabbitCareFactory and its
 *   products; no existing class needs to change (Open/Closed Principle).
 */
public interface PetCareFactory {
    Pet createPet(String petId, String name, Owner owner);
    GroomingService createGroomingService();
}
