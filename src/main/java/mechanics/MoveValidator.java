package mechanics;

import model.Card;
import model.GameState;
import model.Player;

public class MoveValidator {

    private final GameState state;

    public MoveValidator(GameState state) {
        this.state = state;

    }

    /**
     * Проверяет, может ли защищающая карта побить атакующую
     *
     * @param attackingCard атакующая карта
     * @param defendingCard карта, которой пытаются отбиться
     * @return true, если защищающая карта бьёт атакующую
     */
    public boolean canBeat(Card attackingCard, Card defendingCard) {

        if (attackingCard.suit() == defendingCard.suit()) {
            return defendingCard.rank().getValue() > attackingCard.rank().getValue();
        }

        if (defendingCard.suit() == state.getTrumpSuit() && attackingCard.suit() != state.getTrumpSuit()) {
            return true;
        }

        return false;
    }

    /**
     * Проверяет, есть ли указанная карта в руке игрока
     *
     * @param player игрок, чья рука проверяется
     * @param card карта для поиска
     * @return true, если карта есть в руке игрока
     */
    public boolean hasCard(Player player, Card card) {
        return player.getHand().contains(card);
    }
}
