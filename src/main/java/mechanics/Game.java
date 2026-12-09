package mechanics;

import model.Attack;
import model.Card;
import model.GameState;
import model.Player;

public class Game {

    private final GameState state;

    public Game(GameState state) {
        this.state = state;
    }

    private boolean canBeat(Card attackingCard, Card defendingCard) {

        if (attackingCard.suit() == defendingCard.suit()) {
            return defendingCard.rank().getValue() > attackingCard.rank().getValue();
        }

        if (defendingCard.suit() == state.getTrumpSuit() && attackingCard.suit() != state.getTrumpSuit()) {
            return true;
        }

        return false;
    }

    /**
     * Позволяет совершить атаку
     *
     * @param card карта, которой атакуют
     */
    public void attack(Card card) {
        Player attacker = state.getPlayers().get(state.getAttackerIndex());

        if (!attacker.getHand().contains(card)) {
            throw new IllegalArgumentException("У игрока нет такой карты");
        }

        attacker.removeCard(card);

        Attack attack = new Attack(card);
        state.addAttack(attack);
    }

    /**
     * Позволяет отбить атаку
     *
     * @param card карта, которой отбиваются
     */
    public void defend(Card card) {
        Attack targetAttack = null;

        Player defender = state.getPlayers().get(state.getDefenderIndex());

        for (Attack attack : state.getAttacks()) {
            if (!attack.isDefended()) {
                targetAttack = attack;
                break;
            }
        }

        if (targetAttack == null) {
            throw new IllegalArgumentException("Нет атаки, которую нужно отбить");
        }

        if (!defender.getHand().contains(card)) {
            throw new IllegalArgumentException("У игрока нет такой карты");
        }

        if (!canBeat(targetAttack.getAttackingCard(), card)) {
            throw new IllegalArgumentException("Этой картой нельзя отбиться");
        }

        targetAttack.setDefendingCard(card);

        defender.removeCard(card);
    }

    /**
     * Проверяет, все ли атаки были отбиты
     *
     * @return true, если все атаки отбиты
     */
    public boolean allAttacksDefended() {

        for (Attack attack : state.getAttacks()) {
            if (!attack.isDefended()) {
                return false;
            }
        }

        return true;
    }

    /**
     * Завершение раунда
     */
    public void finishRound() {
        if (!allAttacksDefended()) {
            throw new IllegalArgumentException("Не все атаки отбиты");
        }

        state.discardAttacks();
    }
}
