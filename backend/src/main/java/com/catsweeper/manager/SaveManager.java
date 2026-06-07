package com.catsweeper.manager;

import com.catsweeper.model.interfaces.Savable;
import com.catsweeper.repository.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Thin facade over {@link InMemoryStore} that knows only the {@link Savable}
 * abstraction — perfect example of polymorphism. The same {@code save}
 * method works for {@link com.catsweeper.model.Game} and
 * {@link com.catsweeper.model.Player}.
 */
@Component
public class SaveManager {

    private final InMemoryStore store;

    @Autowired
    public SaveManager(InMemoryStore store) { this.store = store; }

    public void save(String namespace, String id, Savable s) {
        store.put(namespace, id, s.toSnapshot());
    }

    public boolean load(String namespace, String id, Savable target) {
        Map<String, Object> snap = store.get(namespace, id);
        if (snap == null) return false;
        target.fromSnapshot(snap);
        return true;
    }

    public void delete(String namespace, String id) {
        store.remove(namespace, id);
    }

    public boolean exists(String namespace, String id) {
        return store.get(namespace, id) != null;
    }
}
