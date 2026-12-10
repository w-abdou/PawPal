package pawpal;

/**
 * DESIGN PATTERN: OBSERVER (Subject interface)
 * Methods required by the pattern:
 *   addObserver()    - attach an observer
 *   removeObserver() - detach an observer
 *   notifyObservers() - call update() on every attached observer
 */
public interface Subject {
    void addObserver(SessionObserver observer);
    void removeObserver(SessionObserver observer);
    void notifyObservers();
}
