package pawpal;

/**
 * DESIGN PATTERN: OBSERVER (Observer interface)
 * Every observer must implement update(). The subject PUSHES the session and
 * the number of free places as parameters (push model).
 */
public interface SessionObserver {
    void update(DaycareSession session, int freePlaces);
}
