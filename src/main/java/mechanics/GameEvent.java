package mechanics;

import model.Card;
import model.Player;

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

    public GameEventType getType() {
        return type;
    }

    public Player getPlayer() {
        return player;
    }

    public Card getCard() {
        return card;
    }
}
