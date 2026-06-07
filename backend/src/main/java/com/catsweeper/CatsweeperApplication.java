package com.catsweeper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Catsweeper application bootstrap.
 * <p>
 * The backend is responsible for ALL game logic — board generation, recursive
 * reveals, neighbor counts, win/loss detection, scoring, statistics, save/load,
 * power-ups, and achievements. The frontend is a pure rendering layer.
 */
@SpringBootApplication
public class CatsweeperApplication {
    public static void main(String[] args) {
        SpringApplication.run(CatsweeperApplication.class, args);
    }
}
