
package console;

import mechanics.Game;
import mechanics.GameEvent;
import mechanics.GameInitializer;
import mechanics.MoveValidator;
import model.Attack;
import model.Card;
import model.GameState;
import model.Player;
import bots.BotStrategy;
import bots.TransferBot;

import java.util.List;
import java.util.Random;

/**
 * Запускает консольную симуляцию игры в дурака
 * с использованием ботов.
 */
public class Main {

    public static void main(String[] args) {

        List<Player> players = List.of(new Player("Игрок 1", List.of()), new Player("Игрок 2", List.of()));

        GameInitializer initializer = new GameInitializer(new Random(42));
        GameState state = initializer.initialize(players);

        Game game = new Game(state);

        MoveValidator moveValidator = new MoveValidator(state);
        BotStrategy bot = new TransferBot(moveValidator);
        GameLogPrinter printer = new GameLogPrinter();

        int printedEvents = 0;

        gameLoop:
        while (!game.isGameOver()) {

            Player attacker = state.getPlayers().get(state.getAttackerIndex());

            Player defender = state.getPlayers().get(state.getDefenderIndex());

            Card attackingCard = bot.chooseCardToAttack(attacker);

            if (attackingCard == null) {
                break;
            }

            game.attack(attackingCard);

            if (game.isGameOver()) {
                break gameLoop;
            }

            Card transferCard = bot.chooseCardToTransfer(defender, state.getAttacks());

            if (transferCard != null) {
                game.transferAttack(transferCard);

                if (game.isGameOver()) {
                    break gameLoop;
                }
            }

            Player currentDefender = state.getPlayers().get(state.getDefenderIndex());

            boolean defenderTookCards = false;

            while (true) {

                Attack nextAttack = state.getAttacks().stream().filter(attack -> !attack.isDefended()).findFirst().orElse(null);

                if (nextAttack == null) {
                    break;
                }

                Card defendingCard = bot.chooseCardToDefend(currentDefender, nextAttack.getAttackingCard());

                if (defendingCard == null) {
                    defenderTookCards = true;
                    break;
                }

                game.defend(defendingCard);

                if (game.isGameOver()) {
                    break gameLoop;
                }

                for (Player player : state.getPlayers()) {

                    if (player == currentDefender) {
                        continue;
                    }

                    if (state.getAttacks().size() >= state.getMaxAttacks()) {
                        break;
                    }

                    Card cardToThrow = bot.chooseCardToThrow(player, state.getAttacks());

                    if (cardToThrow != null) {
                        game.throwCard(player, cardToThrow);

                        if (game.isGameOver()) {
                            break gameLoop;
                        }
                    }
                }
            }



            game.completeRound(defenderTookCards);

            List<GameEvent> events = game.getEvents();

            printer.printEvents(events.subList(printedEvents, events.size()));

            printedEvents = events.size();
        }

        List<GameEvent> events = game.getEvents();
        printer.printEvents(events.subList(printedEvents, events.size()));

        if (game.isGameOver()) {
            System.out.println("Проигравший: " + game.getLoser().getName());
        }
    }
}
