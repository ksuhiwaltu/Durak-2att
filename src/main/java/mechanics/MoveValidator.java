package mechanics;

import model.Attack;
import model.Card;
import model.GameState;
import model.Player;

import java.util.List;

/**
 * Проверяет допустимость игровых действий: защиты, подкидывания
 * и перевода карт.
 */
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

        if (attackingCard == null || defendingCard == null) {
            return false;
        }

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

        if (player == null || card == null) {
            return false;
        }

        return player.getHand().contains(card);
    }

    /**
     * Проверяет, можно ли подкинуть карту на стол
     *
     * @param card карта, которую хотят подкинуть
     * @param attacks список атак на столе
     * @return true, если карту можно подкинуть, иначе false
     */
    public boolean canThrowCard(Card card, List<Attack> attacks) {

        if (card == null || attacks == null || attacks.isEmpty()) {
            return false;
        }

        for (Attack attack : attacks) {
            if (card.rank().equals(attack.getAttackingCard().rank())) {
                return true;
            }

            if (attack.getDefendingCard() != null && card.rank().equals(attack.getDefendingCard().rank())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Проверяет, можно ли перевести ход выбранной картой
     *
     * @param card карта для перевода
     * @param attacks карты на столе
     * @return true, если достоинство карты совпадает с одной из карт на столе
     */
    public boolean canTransferCard(Card card, List<Attack> attacks) {

        if (card == null || attacks == null || attacks.isEmpty()) {
            return false;
        }

        return attacks.stream().anyMatch(attack -> attack.getAttackingCard().rank() == card.rank());
    }
}