package bots;

import mechanics.MoveValidator;
import model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SmartTransferBotTest {

    @Test
    void transferInsteadOfUsingTrump() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.NINE);
        Card transferCard = new Card(Suit.DIAMONDS, Rank.NINE);
        Card trumpCard = new Card(Suit.SPADES, Rank.SIX);

        Player attacker = new Player("Игрок 1", List.of(
                new Card(Suit.CLUBS, Rank.SEVEN),
                new Card(Suit.CLUBS, Rank.EIGHT)
        ));

        Player defender = new Player("Игрок 2",
                List.of(transferCard, trumpCard));

        GameState state = new GameState(
                List.of(attacker, defender),
                new Deck(), Suit.SPADES, 0, 1, 2
        );

        state.addAttack(new Attack(attackingCard));

        BotStrategy bot = new SmartTransferBot(
                new MoveValidator(state), state
        );

        assertEquals(transferCard,
                bot.chooseCardToTransfer(defender, state.getAttacks()));
    }

    @Test
    void doNotTransferWithTrumpWhenCanDefend() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.NINE);
        Card transferCard = new Card(Suit.SPADES, Rank.NINE);
        Card defendingCard = new Card(Suit.HEARTS, Rank.TEN);

        Player attacker = new Player("Игрок 1", List.of(
                new Card(Suit.CLUBS, Rank.SEVEN),
                new Card(Suit.CLUBS, Rank.EIGHT)
        ));

        Player defender = new Player("Игрок 2",
                List.of(transferCard, defendingCard));

        GameState state = new GameState(
                List.of(attacker, defender),
                new Deck(), Suit.SPADES, 0, 1, 2
        );

        state.addAttack(new Attack(attackingCard));

        BotStrategy bot = new SmartTransferBot(
                new MoveValidator(state), state
        );

        assertNull(bot.chooseCardToTransfer(
                defender, state.getAttacks()));
    }

    @Test
    void preferNonTrumpCardForDefense() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.SEVEN);
        Card trumpCard = new Card(Suit.SPADES, Rank.SIX);
        Card defendingCard = new Card(Suit.HEARTS, Rank.NINE);

        Player attacker = new Player("Игрок 1", List.of());
        Player defender = new Player("Игрок 2",
                List.of(trumpCard, defendingCard));

        GameState state = new GameState(
                List.of(attacker, defender),
                new Deck(), Suit.SPADES, 0, 1, 2
        );

        BotStrategy bot = new SmartTransferBot(
                new MoveValidator(state), state
        );

        assertEquals(defendingCard,
                bot.chooseCardToDefend(defender, attackingCard));
    }

    @Test
    void doNotTransferWhenNextPlayerHasTooFewCards() {
        Card attackingCard = new Card(Suit.HEARTS, Rank.NINE);
        Card transferCard = new Card(Suit.DIAMONDS, Rank.NINE);

        Player attacker = new Player("Игрок 1", List.of(
                new Card(Suit.CLUBS, Rank.SEVEN)
        ));

        Player defender = new Player("Игрок 2",
                List.of(transferCard));

        GameState state = new GameState(
                List.of(attacker, defender),
                new Deck(), Suit.SPADES, 0, 1, 1
        );

        state.addAttack(new Attack(attackingCard));

        BotStrategy bot = new SmartTransferBot(
                new MoveValidator(state), state
        );

        assertNull(bot.chooseCardToTransfer(
                defender, state.getAttacks()));
    }



}