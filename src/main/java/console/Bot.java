package console;

import mechanics.MoveValidator;
import model.Card;
import model.Player;

public class Bot {

    private final MoveValidator moveValidator;

    public Bot(MoveValidator moveValidator) {
        this.moveValidator = moveValidator;
    }

    public Card chooseCardToDefend(Player defender, Card attackingCard) {

        for (Card card : defender.getHand()) {
            if (moveValidator.canBeat(attackingCard, card)) {
                return card;
            }
        }

        return null;
    }

    public Card chooseCardToAttack(Player attacker) {
        if (attacker.getHand().isEmpty()) {
            return null;
        }

        return attacker.getHand().get(0);
    }


}