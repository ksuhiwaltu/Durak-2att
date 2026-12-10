package mechanics;

import model.Card;
import model.Player;

/**
 * Представляет событие, произошедшее во время игры,
 * и хранит его тип, связанного игрока и карту
 */
public class GameEvent {

    private final GameEventType type;
    private final Player player;
    private final Card card;

    public GameEvent(GameEventType type, Player player, Card card) {
        if (type == null) {
            throw new IllegalArgumentException("Тип события не может быть null");
        }

        this.type = type;
        this.player = player;
        this.card = card;
    }

    /**
     * @return тип события
     */
    public GameEventType getType() {
        return type;
    }

    /**
     * @return игрок, связанный с событием, или null
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * @return карта, связанная с событием, или null
     */
    public Card getCard() {
        return card;
    }
}
