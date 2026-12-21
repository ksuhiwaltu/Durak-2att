package storage;

import mechanics.GameEvent;
import mechanics.GameEventType;
import model.Card;
import model.Player;

import java.util.List;

/**
 * Снимок игрового события для сохранения
 * и воспроизведения партии
 */
public record GameEventSnapshot(GameEventType type, Integer playerIndex, Card card) {

    /**
     * Создает снимок игрового события
     *
     * @param event игровое событие
     * @param players список игроков
     * @return снимок события
     */
    public static GameEventSnapshot fromEvent(
            GameEvent event, List<Player> players) {

        Integer playerIndex = null;

        if (event.getPlayer() != null) {
            playerIndex = players.indexOf(event.getPlayer());

            if (playerIndex == -1) {
                throw new IllegalArgumentException("Игрок не найден");
            }
        }

        return new GameEventSnapshot(event.getType(), playerIndex, event.getCard());
    }
}
