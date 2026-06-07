package com.catsweeper.controller;

import com.catsweeper.dto.ProfileDTO;
import com.catsweeper.model.Player;
import com.catsweeper.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ProfileService profileService;

    @Autowired
    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    public ResponseEntity<ProfileDTO> create(@RequestBody Map<String, String> body) {
        Player p = profileService.getOrCreate(body.get("id"), body.get("name"));
        return ResponseEntity.ok(ProfileDTO.from(p));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileDTO> get(@PathVariable String id) {
        Player p = profileService.load(id);
        if (p == null) p = profileService.getOrCreate(id, null);
        return ResponseEntity.ok(ProfileDTO.from(p));
    }

    @PutMapping("/{id}/name")
    public ResponseEntity<ProfileDTO> rename(@PathVariable String id,
                                             @RequestBody Map<String, String> body) {
        Player p = profileService.getOrCreate(id, null);
        profileService.rename(p, body.get("name"));
        return ResponseEntity.ok(ProfileDTO.from(p));
    }

    @PutMapping("/{id}/theme")
    public ResponseEntity<ProfileDTO> theme(@PathVariable String id,
                                            @RequestBody Map<String, String> body) {
        Player p = profileService.getOrCreate(id, null);
        profileService.setActiveTheme(p, body.get("theme"));
        return ResponseEntity.ok(ProfileDTO.from(p));
    }
}
