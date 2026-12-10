package console;

import mechanics.MoveValidator;
import model.Card;
import model.Player;

/**
 * Представляет простого игрового бота, который выбирает карты
 * для атаки и защиты
 */
public class Bot {

    private final MoveValidator moveValidator;

    public Bot(MoveValidator moveValidator) {
        this.moveValidator = moveValidator;
    }

    /**
     * Выбирает карту, которой можно отбить атакующую карту.
     *
     * @param defender игрок, выполняющий защиту
     * @param attackingCard карта атакующего
     * @return подходящая карта или null, если отбиться нечем
     */
    public Card chooseCardToDefend(Player defender, Card attackingCard) {

        for (Card card : defender.getHand()) {
            if (moveValidator.canBeat(attackingCard, card)) {
                return card;
            }
        }

        return null;
    }

    /**
     * Выбирает первую карту из руки игрока для атаки.
     *
     * @param attacker игрок, выполняющий атаку
     * @return выбранная карта или null, если рука пуста
     */
    public Card chooseCardToAttack(Player attacker) {
        if (attacker.getHand().isEmpty()) {
            return null;
        }

        return attacker.getHand().get(0);
    }


}