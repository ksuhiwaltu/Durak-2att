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

    @Test
    void journalContainsGameEvents() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card defendingCard = new Card(Suit.HEARTS, Rank.EIGHT);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of(defendingCard));

        GameState state = new GameState(List.of(attacker, defender), new Deck(), Suit.SPADES, 0, 1, 1);

        GameSnapshot initialState = GameSnapshot.fromState(state);
        Game game = new Game(state);

        game.attack(attackingCard);
        game.defend(defendingCard);

        GameJournal journal = GameJournal.fromGame(initialState, game, state.getPlayers());

        assertEquals(2, journal.events().size());
        assertEquals(attackingCard, journal.events().get(0).card());
        assertEquals(defendingCard, journal.events().get(1).card());
    }

    @Test
    void saveAndLoadJournal() throws IOException {
        List<Player> players = List.of(
                new Player("Игрок 1", List.of()),
                new Player("Игрок 2", List.of())
        );

        GameInitializer initializer = new GameInitializer(new Random(42));
        GameState state = initializer.initialize(players);

        GameSnapshot initialState = GameSnapshot.fromState(state);
        Game game = new Game(state);

        Player attacker = state.getPlayers().get(state.getAttackerIndex());

        game.attack(attacker.getHand().get(0));

        GameJournal journal = GameJournal.fromGame(
                initialState, game, state.getPlayers()
        );

        GameStateStorage storage = new GameStateStorage();
        Path path = tempDir.resolve("journal.json");

        storage.saveJournal(journal, path);

        GameJournal restoredJournal = storage.loadJournal(path);

        assertEquals(journal, restoredJournal);
    }

    @Test
    void replayGameAfterDefend() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card defendingCard = new Card(Suit.HEARTS, Rank.EIGHT);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of(defendingCard));

        GameState state = new GameState(
                List.of(attacker, defender),
                new Deck(), Suit.SPADES, 0, 1, 1
        );

        GameSnapshot initialState = GameSnapshot.fromState(state);
        Game game = new Game(state);

        game.attack(attackingCard);
        game.defend(defendingCard);
        game.completeRound(false);

        GameJournal journal = GameJournal.fromGame(initialState, game, state.getPlayers());

        GameReplayer replayer = new GameReplayer();
        GameState restoredState = replayer.replay(journal);

        assertEquals(GameSnapshot.fromState(state), GameSnapshot.fromState(restoredState));
    }

    @Test
    void replayGameAfterTakingCards() throws IOException {
        List<Player> players = List.of(
                new Player("Игрок 1", List.of()),
                new Player("Игрок 2", List.of())
        );

        GameInitializer initializer = new GameInitializer(new Random(42));
        GameState state = initializer.initialize(players);

        GameSnapshot initialState = GameSnapshot.fromState(state);
        Game game = new Game(state);

        Player attacker = state.getPlayers().get(state.getAttackerIndex());

        game.attack(attacker.getHand().get(0));
        game.completeRound(true);

        GameJournal journal = GameJournal.fromGame(initialState, game, state.getPlayers());

        GameStateStorage storage = new GameStateStorage();
        Path path = tempDir.resolve("replay.json");

        storage.saveJournal(journal, path);

        GameJournal restoredJournal = storage.loadJournal(path);

        GameReplayer replayer = new GameReplayer();
        GameState restoredState = replayer.replay(restoredJournal);

        assertEquals(GameSnapshot.fromState(state), GameSnapshot.fromState(restoredState));
    }

    @Test
    void replayGameAfterTransfer() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card transferCard = new Card(Suit.DIAMONDS, Rank.SEVEN);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of(transferCard));

        Player nextDefender = new Player("Игрок 3", List.of(
                new Card(Suit.HEARTS, Rank.EIGHT),
                new Card(Suit.DIAMONDS, Rank.NINE)
        ));

        GameState state = new GameState(
                List.of(attacker, defender, nextDefender),
                new Deck(), Suit.SPADES, 0, 1, 1
        );

        GameSnapshot initialState = GameSnapshot.fromState(state);
        Game game = new Game(state);

        game.attack(attackingCard);
        game.transferAttack(transferCard);

        GameJournal journal = GameJournal.fromGame(initialState, game, state.getPlayers());

        GameReplayer replayer = new GameReplayer();
        GameState restoredState = replayer.replay(journal);

        assertEquals(GameSnapshot.fromState(state), GameSnapshot.fromState(restoredState));

        assertEquals(2, restoredState.getDefenderIndex());
    }

    @Test
    void replayGameAfterThrowCard() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card defendingCard = new Card(Suit.HEARTS, Rank.EIGHT);
        Card throwCard = new Card(Suit.DIAMONDS, Rank.EIGHT);

        Player attacker = new Player(
                "Игрок 1", List.of(attackingCard, throwCard)
        );

        Player defender = new Player("Игрок 2", List.of(
                defendingCard,
                new Card(Suit.SPADES, Rank.NINE)
        ));

        GameState state = new GameState(
                List.of(attacker, defender),
                new Deck(), Suit.SPADES, 0, 1, 2
        );

        GameSnapshot initialState = GameSnapshot.fromState(state);
        Game game = new Game(state);

        game.attack(attackingCard);
        game.defend(defendingCard);
        game.throwCard(attacker, throwCard);

        GameJournal journal = GameJournal.fromGame(
                initialState, game, state.getPlayers()
        );

        GameReplayer replayer = new GameReplayer();
        GameState restoredState = replayer.replay(journal);

        assertEquals(GameSnapshot.fromState(state), GameSnapshot.fromState(restoredState));

        assertEquals(2, restoredState.getAttacks().size());
    }
}
