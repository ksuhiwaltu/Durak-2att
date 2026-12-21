package storage;

import mechanics.Game;
import model.Player;

import java.util.List;

/**
 * Журнал партии, содержащий начальное состояние
 * игры и последовательность игровых событий
 */
public record GameJournal( GameSnapshot initialState, List<GameEventSnapshot> events) {

    public GameJournal {
        events = List.copyOf(events);
    }

    /**
     * Создает журнал партии
     *
     * @param initialState снимок начального состояния игры
     * @param game текущая игра
     * @param players список игроков текущей партии
     * @return журнал партии
     */
    public static GameJournal fromGame(GameSnapshot initialState, Game game, List<Player> players) {
        List<GameEventSnapshot> events = game.getEvents().stream()
                .map(event -> GameEventSnapshot.fromEvent(event, players))
                .toList();

        return new GameJournal(initialState, events);
    }
}
