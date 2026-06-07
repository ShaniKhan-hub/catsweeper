package com.catsweeper.service;

import com.catsweeper.manager.SaveManager;
import com.catsweeper.model.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProfileService {

    public static final String NS = "profiles";

    private final SaveManager saveManager;

    @Autowired
    public ProfileService(SaveManager saveManager) { this.saveManager = saveManager; }

    public Player getOrCreate(String id, String name) {
        Player p = new Player(
                (id == null || id.isBlank()) ? UUID.randomUUID().toString() : id,
                (name == null || name.isBlank()) ? "Curious Cat" : name);
        if (!saveManager.load(NS, p.getId(), p)) {
            saveManager.save(NS, p.getId(), p);
        }
        return p;
    }

    public Player load(String id) {
        Player p = new Player(id, "Curious Cat");
        return saveManager.load(NS, id, p) ? p : null;
    }

    public void save(Player p) { saveManager.save(NS, p.getId(), p); }

    public void setActiveTheme(Player p, String themeId) {
        p.setActiveTheme(themeId);
        save(p);
    }

    public void rename(Player p, String name) {
        if (name != null && !name.isBlank()) {
            p.setName(name.trim());
            save(p);
        }
    }
}
