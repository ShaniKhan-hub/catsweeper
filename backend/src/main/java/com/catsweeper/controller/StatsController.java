package com.catsweeper.controller;

import com.catsweeper.dto.StatsDTO;
import com.catsweeper.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/players/{playerId}")
public class StatsController {

    private final StatsService statsService;

    @Autowired
    public StatsController(StatsService statsService) { this.statsService = statsService; }

    @GetMapping("/stats")
    public ResponseEntity<StatsDTO> stats(@PathVariable String playerId) {
        StatsDTO s = statsService.statsFor(playerId);
        return s == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(s);
    }

    @GetMapping("/achievements")
    public Map<String, Object> achievements(@PathVariable String playerId) {
        return statsService.achievementsFor(playerId);
    }

    @GetMapping("/themes")
    public Map<String, Object> themes(@PathVariable String playerId) {
        return statsService.themesFor(playerId);
    }
}
