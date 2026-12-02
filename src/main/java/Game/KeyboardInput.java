package Game;

import java.util.HashSet;
import java.util.Set;
import javafx.scene.input.KeyCode;

/**
 * Remembers every key that is held down, so both players can drive at the same time.
 */
public class KeyboardInput {

    private final Set<KeyCode> pressed = new HashSet<>();

    public void press(KeyCode key) {
        pressed.add(key);
    }

    public void release(KeyCode key) {
        pressed.remove(key);
    }

    public boolean isPressed(KeyCode key) {
        return pressed.contains(key);
    }

    public void clear() {
        pressed.clear();
    }
}
