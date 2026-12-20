package storage;

import mechanics.Game;
import model.*;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import mechanics.GameInitializer;
import java.nio.file.Files;
import java.util.Random;

import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

public class GameStateStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void saveAndLoadGameState() throws IOException {
        List<Player> players = List.of(
                new Player("Игрок 1", List.of()),
                new Player("Игрок 2", List.of())
        );

        GameInitializer initializer = new GameInitializer(new Random(42));
        GameState state = initializer.initialize(players);

        GameStateStorage storage = new GameStateStorage();
        Path path = tempDir.resolve("save.json");

        storage.save(state, path);

        assertTrue(Files.exists(path));

        GameState restoredState = storage.load(path);

        assertEquals(GameSnapshot.fromState(state), GameSnapshot.fromState(restoredState));
    }

    @Test
    void saveAndLoadDuringRound() throws IOException {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card defendingCard = new Card(Suit.HEARTS, Rank.EIGHT);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of(defendingCard));

        GameState state = new GameState(List.of(attacker, defender),
                new Deck(List.of(new Card(Suit.SPADES, Rank.SIX))),
                Suit.SPADES, 0, 1, 1
        );

        Game game = new Game(state);
        game.attack(attackingCard);

        GameStateStorage storage = new GameStateStorage();
        Path path = tempDir.resolve("round.json");

        storage.save(state, path);

        GameState restoredState = storage.load(path);

        assertEquals(GameSnapshot.fromState(state), GameSnapshot.fromState(restoredState));

        Game restoredGame = new Game(restoredState);
        restoredGame.defend(defendingCard);

        assertTrue(restoredState.getAttacks().get(0).isDefended());
    }

    @Test
    void loadNonExistentFile() {
        GameStateStorage storage = new GameStateStorage();
        Path path = tempDir.resolve("missing.json");

        assertThrows(IOException.class, () -> storage.load(path));
    }
}
