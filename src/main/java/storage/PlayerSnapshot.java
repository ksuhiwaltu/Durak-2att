package storage;

import model.Card;
import model.Player;

import java.util.List;

/**
 * Снимок состояния игроков
 *
 * @param name имя
 * @param hand карты в руке
 */
public record PlayerSnapshot(String name, List<Card> hand) {

    public PlayerSnapshot {
        hand = List.copyOf(hand);
    }

    /**
     * Создает снимок игрока
     *
     * @param player игрок
     * @return снимок игрока
     */
    public static PlayerSnapshot fromPlayer(Player player) {
        return new PlayerSnapshot(player.getName(), player.getHand());
    }

    /**
     * Восстанавливает игрока из снимка
     *
     * @return восстановленный игрок
     */
    public Player toPlayer() {
        return new Player(name, hand);
    }
}