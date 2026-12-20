package bots;

import mechanics.MoveValidator;
import model.Attack;
import model.Card;
import model.Player;

import java.util.List;

/**
 * Абстрактный класс бота,
 * содержащий общую логику выбора карт
 */
public abstract class AbstractBot implements BotStrategy {

    protected final MoveValidator moveValidator;

    /**
     * Создает бота
     *
     * @param moveValidator объект проверки допустимости ходов
     */
    protected AbstractBot(MoveValidator moveValidator) {
        this.moveValidator = moveValidator;
    }

    /**
     * Выбирает первую карту из руки игрока для атаки
     *
     * @param attacker атакующий
     * @return выбранная карта или null, если рука пуста
     */
    @Override
    public Card chooseCardToAttack(Player attacker) {
        if (attacker.getHand().isEmpty()) {
            return null;
        }

        return attacker.getHand().get(0);
    }

    /**
     * Выбирает карту, которой можно отбить атакующую карту
     *
     * @param defender защищающийся игрок
     * @param attackingCard атакующая карта
     * @return подходящая карта или null, если отбиться нечем
     */
    @Override
    public Card chooseCardToDefend(Player defender, Card attackingCard) {

        for (Card card : defender.getHand()) {
            if (moveValidator.canBeat(attackingCard, card)) {
                return card;
            }
        }

        return null;
    }

    /**
     * Выбирает карту для подкидывания
     *
     * @param player игрок, подкидывающий карту
     * @param attacks список атак на столе
     * @return подходящая карта или null
     */
    @Override
    public Card chooseCardToThrow(Player player, List<Attack> attacks) {

        for (Card card : player.getHand()) {
            if (moveValidator.canThrowCard(card, attacks)) {
                return card;
            }
        }

        return null;
    }
}
