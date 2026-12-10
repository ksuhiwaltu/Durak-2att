package console;

import mechanics.Game;
import mechanics.GameEvent;
import mechanics.GameInitializer;
import mechanics.MoveValidator;
import model.Card;
import model.GameState;
import model.Player;

import java.util.List;
import java.util.Random;

/**
 * Запускает консольную симуляцию игры в дурака
 * с использованием ботов.
 */
public class Main {

    /**
     * Создаёт игроков, инициализирует игру и запускает симуляцию.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {

        List<Player> players = List.of(new Player("Игрок 1", List.of()), new Player("Игрок 2", List.of()));

        GameInitializer initializer = new GameInitializer(new Random(42));

        GameState state = initializer.initialize(players);

        Game game = new Game(state);

        MoveValidator moveValidator = new MoveValidator(state);
        Bot bot = new Bot(moveValidator);
        GameLogPrinter printer = new GameLogPrinter();

        int printedEvents = 0;

        while (!game.isGameOver()) {

            Player attacker = state.getPlayers().get(state.getAttackerIndex());
            Player defender = state.getPlayers().get(state.getDefenderIndex());

            Card attackingCard = bot.chooseCardToAttack(attacker);

            if (attackingCard == null) {
                break;
            }

            game.attack(attackingCard);

            Card defendingCard = bot.chooseCardToDefend(
                    defender,
                    attackingCard
            );

            if (defendingCard == null) {
                game.completeRound(true);
            } else {
                game.defend(defendingCard);
                game.completeRound(false);
            }

            List<GameEvent> events = game.getEvents();

            printer.printEvents(
                    events.subList(printedEvents, events.size())
            );

            printedEvents = events.size();
        }
    }
}
