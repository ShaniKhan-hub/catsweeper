package com.catsweeper.controller;

import com.catsweeper.dto.GameStateDTO;
import com.catsweeper.dto.MoveRequest;
import com.catsweeper.dto.NewGameRequest;
import com.catsweeper.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    @Autowired
    public GameController(GameService gameService) { this.gameService = gameService; }

    @PostMapping
    public ResponseEntity<GameStateDTO> newGame(@RequestBody NewGameRequest req) {
        return ResponseEntity.ok(gameService.newGame(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GameStateDTO> get(@PathVariable String id) {
        GameStateDTO dto = gameService.get(id);
        return dto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto);
    }

    @PostMapping("/{id}/move")
    public ResponseEntity<GameStateDTO> move(@PathVariable String id,
                                             @RequestBody MoveRequest req) {
        GameStateDTO dto = gameService.move(id, req);
        return dto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto);
    }

    @PostMapping("/{id}/restart")
    public ResponseEntity<GameStateDTO> restart(@PathVariable String id) {
        GameStateDTO dto = gameService.restart(id);
        return dto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto);
    }
}
