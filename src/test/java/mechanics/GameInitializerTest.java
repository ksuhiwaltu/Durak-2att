package mechanics;

import model.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class GameInitializerTest {

    @Test
    void initializeGameWithTwoPlayers() {
        List<Player> players = List.of(new Player("Игрок 1", List.of()), new Player("Игрок 2", List.of()));

        GameInitializer initializer = new GameInitializer(new Random(42));

        GameState state = initializer.initialize(players);

        assertEquals(2, state.getPlayers().size());
        assertEquals(6, state.getPlayers().get(0).getHand().size());
        assertEquals(6, state.getPlayers().get(1).getHand().size());
        assertEquals(24, state.getDeck().size());
        assertNotEquals(state.getAttackerIndex(), state.getDefenderIndex());
    }

    @Test
    void initializeGameWithOnePlayer() {
        List<Player> players = List.of(new Player("Игрок 1", List.of()));

        GameInitializer initializer = new GameInitializer(new Random(42));

        assertThrows(IllegalArgumentException.class, () -> initializer.initialize(players));
    }

    @Test
    void initializeGameWithSixPlayers() {
        List<Player> players = List.of(new Player("Игрок 1", List.of()), new Player("Игрок 2", List.of()), new Player("Игрок 3", List.of()), new Player("Игрок 4", List.of()), new Player("Игрок 5", List.of()), new Player("Игрок 6", List.of()));

        GameInitializer initializer = new GameInitializer(new Random(42));

        GameState state = initializer.initialize(players);

        assertEquals(6, state.getPlayers().size());

        for (Player player : state.getPlayers()) {
            assertEquals(6, player.getHand().size());
        }

        assertEquals(0, state.getDeck().size());
    }

    @Test
    void initializeGameWithSevenPlayers() {
        List<Player> players = List.of(new Player("Игрок 1", List.of()), new Player("Игрок 2", List.of()), new Player("Игрок 3", List.of()), new Player("Игрок 4", List.of()), new Player("Игрок 5", List.of()), new Player("Игрок 6", List.of()), new Player("Игрок 7", List.of()));

        GameInitializer initializer = new GameInitializer(new Random(42));

        assertThrows(IllegalArgumentException.class, () -> initializer.initialize(players));
    }

    @Test
    void initializeGameWithNullPlayers() {
        GameInitializer initializer = new GameInitializer(new Random(42));

        assertThrows(IllegalArgumentException.class, () -> initializer.initialize(null));
    }

    @Test
    void initializeGameWithNullPlayer() {
        List<Player> players = java.util.Arrays.asList(new Player("Игрок 1", List.of()), null);

        GameInitializer initializer = new GameInitializer(new Random(42));

        assertThrows(IllegalArgumentException.class, () -> initializer.initialize(players));
    }

    @Test
    void initializeGameWithSameSeedProducesSameDeal() {
        List<Player> players1 = List.of(new Player("Игрок 1", List.of()), new Player("Игрок 2", List.of()));

        List<Player> players2 = List.of(new Player("Игрок 1", List.of()), new Player("Игрок 2", List.of()));

        GameInitializer initializer1 = new GameInitializer(new Random(42));
        GameInitializer initializer2 = new GameInitializer(new Random(42));

        GameState state1 = initializer1.initialize(players1);
        GameState state2 = initializer2.initialize(players2);

        assertEquals(state1.getPlayers().get(0).getHand(), state2.getPlayers().get(0).getHand());
        assertEquals(state1.getPlayers().get(1).getHand(), state2.getPlayers().get(1).getHand());
        assertEquals(state1.getTrumpSuit(), state2.getTrumpSuit());
    }

    @Test
    void createInitializerWithNullRandom() {
        assertThrows(IllegalArgumentException.class, () -> new GameInitializer(null));
    }

    @Test
    void determineTrumpSuitReturnsBottomCardSuit() {
        Deck deck = new Deck();
        Card bottomCard = deck.peekBottomCard();

        GameInitializer initializer = new GameInitializer(new Random(42));

        Suit trumpSuit = initializer.determineTrumpSuit(deck);

        assertEquals(bottomCard.suit(), trumpSuit);
    }

    @Test
    void determineTrumpSuitWithEmptyDeck() {
        Deck deck = new Deck();

        while (deck.size() > 0) {
            deck.takeTopCard();
        }

        GameInitializer initializer = new GameInitializer(new Random(42));

        assertThrows(IllegalArgumentException.class, () -> initializer.determineTrumpSuit(deck));
    }

    @Test
    void determineTrumpSuitWithNullDeck() {
        GameInitializer initializer = new GameInitializer(new Random(42));

        assertThrows(IllegalArgumentException.class, () -> initializer.determineTrumpSuit(null));
    }

    @Test
    void dealCardsGivesSixCardsToEachPlayer() {
        List<Player> players = List.of(new Player("Игрок 1", List.of()), new Player("Игрок 2", List.of()), new Player("Игрок 3", List.of()));

        Deck deck = new Deck();
        GameInitializer initializer = new GameInitializer(new Random(42));

        initializer.dealCards(players, deck);

        for (Player player : players) {
            assertEquals(6, player.getHand().size());
        }

        assertEquals(18, deck.size());
    }

    @Test
    void dealCardsWithNullPlayers() {
        GameInitializer initializer = new GameInitializer(new Random(42));
        Deck deck = new Deck();

        assertThrows(IllegalArgumentException.class, () -> initializer.dealCards(null, deck));
    }

    @Test
    void dealCardsWithNullDeck() {
        GameInitializer initializer = new GameInitializer(new Random(42));

        List<Player> players = List.of(new Player("Игрок 1", List.of()), new Player("Игрок 2", List.of()));

        assertThrows(IllegalArgumentException.class, () -> initializer.dealCards(players, null));
    }

    @Test
    void determineFirstAttackerChoosesPlayerWithLowestTrump() {
        List<Player> players = List.of(new Player("Игрок 1", List.of(new Card(Suit.HEARTS, Rank.SEVEN))), new Player("Игрок 2", List.of(new Card(Suit.HEARTS, Rank.SIX))), new Player("Игрок 3", List.of(new Card(Suit.SPADES, Rank.SIX))));

        GameInitializer initializer = new GameInitializer(new Random(42));

        int attackerIndex = initializer.determineFirstAttacker(players, Suit.HEARTS);

        assertEquals(1, attackerIndex);
    }

    @Test
    void determineFirstAttackerWhenNoPlayerHasTrump() {
        List<Player> players = List.of(new Player("Игрок 1", List.of(new Card(Suit.HEARTS, Rank.SEVEN))), new Player("Игрок 2", List.of(new Card(Suit.DIAMONDS, Rank.SIX))));

        GameInitializer initializer = new GameInitializer(new Random(42));

        int attackerIndex = initializer.determineFirstAttacker(players, Suit.SPADES);

        assertEquals(0, attackerIndex);
    }

    @Test
    void determineFirstAttackerWithEmptyPlayers() {
        GameInitializer initializer = new GameInitializer(new Random(42));

        assertThrows(IllegalArgumentException.class, () -> initializer.determineFirstAttacker(List.of(), Suit.HEARTS));
    }

    @Test
    void determineFirstAttackerWithNullTrumpSuit() {
        List<Player> players = List.of(new Player("Игрок 1", List.of(new Card(Suit.HEARTS, Rank.SIX))), new Player("Игрок 2", List.of(new Card(Suit.SPADES, Rank.SEVEN))));

        GameInitializer initializer = new GameInitializer(new Random(42));

        assertThrows(IllegalArgumentException.class, () -> initializer.determineFirstAttacker(players, null));
    }

}
