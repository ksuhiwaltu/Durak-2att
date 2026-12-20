package mechanics;

import bots.BotStrategy;
import bots.TransferBot;
import bots.ClassicBot;
import model.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class GameTest {

    @Test
    void attackRemovesCardFromPlayerHand() {
        Card card = new Card(Suit.HEARTS, Rank.SEVEN);

        Player attacker = new Player("Игрок 1", List.of(card));
        Player defender = new Player("Игрок 2", List.of());

        GameState state = new GameState(List.of(attacker, defender), new Deck(), Suit.SPADES, 0, 1, 6);

        Game game = new Game(state);

        game.attack(card);

        assertFalse(attacker.getHand().contains(card));
        assertEquals(1, state.getAttacks().size());
        assertEquals(card, state.getAttacks().get(0).getAttackingCard());
    }

    @Test
    void attackWithCardNotInHand() {
        Player attacker = new Player("Игрок 1", List.of());
        Player defender = new Player("Игрок 2", List.of());

        GameState state = new GameState(List.of(attacker, defender), new Deck(), Suit.SPADES, 0, 1, 6);

        Game game = new Game(state);

        Card card = new Card(Suit.HEARTS, Rank.SEVEN);

        assertThrows(IllegalArgumentException.class, () -> game.attack(card));
    }

    @Test
    void defendWithHigherCardOfSameSuit() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card defendingCard = new Card(Suit.HEARTS, Rank.EIGHT);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of(defendingCard));

        GameState state = new GameState(List.of(attacker, defender), new Deck(), Suit.SPADES, 0, 1, 6);

        Game game = new Game(state);

        game.attack(attackingCard);
        game.defend(defendingCard);

        assertFalse(defender.getHand().contains(defendingCard));
        assertTrue(state.getAttacks().get(0).isDefended());
        assertEquals(defendingCard, state.getAttacks().get(0).getDefendingCard());
    }

    @Test
    void defendWithLowerCardOfSameSuit() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.EIGHT);
        Card defendingCard = new Card(Suit.HEARTS, Rank.SEVEN);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of(defendingCard));

        GameState state = new GameState(List.of(attacker, defender), new Deck(), Suit.SPADES, 0, 1, 6);

        Game game = new Game(state);

        game.attack(attackingCard);

        assertThrows(IllegalArgumentException.class, () -> game.defend(defendingCard));

        assertTrue(defender.getHand().contains(defendingCard));
    }

    @Test
    void defendWithTrumpCard() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.ACE);
        Card defendingCard = new Card(Suit.SPADES, Rank.SIX);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of(defendingCard));

        GameState state = new GameState(List.of(attacker, defender), new Deck(), Suit.SPADES, 0, 1, 6);

        Game game = new Game(state);

        game.attack(attackingCard);
        game.defend(defendingCard);

        assertTrue(state.getAttacks().get(0).isDefended());
        assertFalse(defender.getHand().contains(defendingCard));
    }

    @Test
    void defendWithCardOfDifferentSuit() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card defendingCard = new Card(Suit.DIAMONDS, Rank.ACE);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of(defendingCard));

        GameState state = new GameState(List.of(attacker, defender), new Deck(), Suit.SPADES, 0, 1, 6);

        Game game = new Game(state);

        game.attack(attackingCard);

        assertThrows(IllegalArgumentException.class, () -> game.defend(defendingCard));

        assertTrue(defender.getHand().contains(defendingCard));
    }

    @Test
    void defendWithCardNotInHand() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card defendingCard = new Card(Suit.HEARTS, Rank.EIGHT);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of());

        GameState state = new GameState(List.of(attacker, defender), new Deck(), Suit.SPADES, 0, 1, 6);

        Game game = new Game(state);
        game.attack(attackingCard);

        assertThrows(IllegalArgumentException.class, () -> game.defend(defendingCard));

        assertFalse(state.getAttacks().get(0).isDefended());
    }

    @Test
    void fullGameWithFixedSeed() {
        List<Player> players = List.of(new Player("Игрок 1", List.of()), new Player("Игрок 2", List.of()));

        GameInitializer initializer = new GameInitializer(new Random(42));
        GameState state = initializer.initialize(players);
        Game game = new Game(state);

        MoveValidator moveValidator = new MoveValidator(state);
        BotStrategy bot = new TransferBot(moveValidator);

        while (!game.isGameOver()) {
            Player attacker = state.getPlayers().get(state.getAttackerIndex());
            Player defender = state.getPlayers().get(state.getDefenderIndex());

            Card attackingCard = bot.chooseCardToAttack(attacker);
            game.attack(attackingCard);

            if (game.isGameOver()) {
                break;
            }

            Card defendingCard = bot.chooseCardToDefend(defender, attackingCard);

            if (defendingCard == null) {
                game.completeRound(true);
            } else {
                game.defend(defendingCard);

                if (game.isGameOver()) {
                    break;
                }

                game.completeRound(false);
            }
        }

        assertTrue(game.isGameOver());
        assertNotNull(game.getLoser());
    }

    @Test
    void classicBotDoesNotTransfer() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card transferCard = new Card(Suit.DIAMONDS, Rank.SEVEN);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of(transferCard));

        GameState state = new GameState(List.of(attacker, defender), new Deck(), Suit.SPADES, 0, 1, 1);

        state.addAttack(new Attack(attackingCard));

        MoveValidator validator = new MoveValidator(state);
        BotStrategy bot = new ClassicBot(validator);

        assertNull(bot.chooseCardToTransfer(defender, state.getAttacks()));
    }

    @Test
    void transferBotChoosesTransferCard() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card transferCard = new Card(Suit.DIAMONDS, Rank.SEVEN);

        Player attacker = new Player("Игрок 1", List.of(attackingCard));
        Player defender = new Player("Игрок 2", List.of(transferCard));

        Player nextDefender = new Player("Игрок 3", List.of(new Card(Suit.HEARTS, Rank.EIGHT), new Card(Suit.SPADES, Rank.SIX)));

        GameState state = new GameState(List.of(attacker, defender, nextDefender), new Deck(), Suit.SPADES, 0, 1, 1);

        state.addAttack(new Attack(attackingCard));

        MoveValidator validator = new MoveValidator(state);
        BotStrategy bot = new TransferBot(validator);

        assertEquals(transferCard, bot.chooseCardToTransfer(defender, state.getAttacks()));
    }
}
