package simulation;

import bots.*;
import mechanics.GameInitializer;
import mechanics.MoveValidator;
import model.GameState;
import model.Player;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import storage.GameSnapshot;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class GameRunnerTest {

    @Test
    @Timeout(5)
    void playGameWithDifferentBots() {
        List<Player> players = List.of(
                new Player("Игрок 1", List.of()),
                new Player("Игрок 2", List.of())
        );

        GameInitializer initializer = new GameInitializer(new Random(42));
        GameState state = initializer.initialize(players);

        MoveValidator validator = new MoveValidator(state);

        List<BotStrategy> bots = List.of(
                new ClassicBot(validator),
                new TransferBot(validator)
        );

        GameRunner runner = new GameRunner(state, bots);

        Player loser = runner.playGame();

        assertTrue(runner.getGame().isGameOver());
        assertNotNull(loser);
        assertTrue(players.contains(loser));
    }

    @Test
    @Timeout(5)
    void playGameWithThreeBots() {
        List<Player> players = List.of(
                new Player("Игрок 1", List.of()),
                new Player("Игрок 2", List.of()),
                new Player("Игрок 3", List.of())
        );

        GameInitializer initializer = new GameInitializer(new Random(42));
        GameState state = initializer.initialize(players);

        MoveValidator validator = new MoveValidator(state);

        List<BotStrategy> bots = List.of(
                new ClassicBot(validator),
                new TransferBot(validator),
                new SmartTransferBot(validator, state)
        );

        GameRunner runner = new GameRunner(state, bots);

        Player loser = runner.playGame();

        assertTrue(runner.getGame().isGameOver());
        assertNotNull(loser);
        assertFalse(loser.getHand().isEmpty());
    }

    @Test
    void invalidNumberOfBots() {
        List<Player> players = List.of(
                new Player("Игрок 1", List.of()),
                new Player("Игрок 2", List.of())
        );

        GameInitializer initializer = new GameInitializer(new Random(42));
        GameState state = initializer.initialize(players);

        MoveValidator validator = new MoveValidator(state);

        List<BotStrategy> bots = List.of(
                new ClassicBot(validator)
        );

        assertThrows(IllegalArgumentException.class,
                () -> new GameRunner(state, bots));
    }

    @Test
    @Timeout(5)
    void sameSeedProducesSameResult() {
        List<Player> players1 = List.of(
                new Player("Игрок 1", List.of()),
                new Player("Игрок 2", List.of())
        );

        List<Player> players2 = List.of(
                new Player("Игрок 1", List.of()),
                new Player("Игрок 2", List.of())
        );

        GameState state1 = new GameInitializer(new Random(42))
                .initialize(players1);

        GameState state2 = new GameInitializer(new Random(42))
                .initialize(players2);

        MoveValidator validator1 = new MoveValidator(state1);
        MoveValidator validator2 = new MoveValidator(state2);

        GameRunner runner1 = new GameRunner(state1, List.of(
                new ClassicBot(validator1),
                new SmartTransferBot(validator1, state1)
        ));

        GameRunner runner2 = new GameRunner(state2, List.of(
                new ClassicBot(validator2),
                new SmartTransferBot(validator2, state2)
        ));

        Player loser1 = runner1.playGame();
        Player loser2 = runner2.playGame();

        assertEquals(loser1.getName(), loser2.getName());

        assertEquals(
                GameSnapshot.fromState(state1),
                GameSnapshot.fromState(state2)
        );
    }


}