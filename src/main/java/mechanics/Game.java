package mechanics;

import model.Attack;
import model.Card;
import model.GameState;
import model.Player;
import java.util.List;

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

    private int nextPlayerIndex(int currentIndex) {
        return (currentIndex + 1) % state.getPlayers().size();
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

    /**
     * Добавляет каждому игроку недостающие карты
     */
    public void drawCards() {

        List<Player> players = state.getPlayers();
        int startIndex = state.getAttackerIndex();

        for (int i = 0; i < players.size(); i++) {
            int playerIndex = (startIndex + i) % players.size();
            Player player = players.get(playerIndex);

             int missingCards = 6 - player.getHand().size();

            while (missingCards > 0 && state.getDeck().size() > 0) {

                player.addCard(state.getDeck().takeTopCard());
                missingCards -= 1;
            }
        }
    }

    /**
     * Устанавливает нового атакующего и защищающегося после раунда
     *
     * @param defenderTookCards true, если защитник забрал карты
     *                          false, если отбился
     */
    public void updateRoles(boolean defenderTookCards) {

        int currentIndex = state.getDefenderIndex();
        int nextPlayer = nextPlayerIndex(currentIndex);

        if (!defenderTookCards) {

            state.setAttackerIndex(currentIndex);
            state.setDefenderIndex(nextPlayer);

        } else {

            state.setAttackerIndex(nextPlayer);
            state.setDefenderIndex(nextPlayerIndex(nextPlayer));
        }
    }

    /**
     * Завершает раунд, определяя куда отправляются карты,
     * раздает недостающие карты и обновляет роли.
     *
     * @param defenderTookCards true, если игрок забирает карты
     *                          false, если отбивает
     */
    public void completeRound(boolean defenderTookCards) {

        if (!defenderTookCards && !allAttacksDefended()) {
            throw new IllegalStateException("Не все атаки отбиты");
        }

        if (defenderTookCards) {
            state.takeAttacksByDefender();
        } else {
            state.discardAttacks();
        }

        drawCards();
        updateRoles(defenderTookCards);
    }

    /**
     * Проверяет, выбыл ли игрок из игры
     *
     * @param player игрок для проверки
     * @return true, когда колода и рука игрока пусты
     */
    public boolean isPlayerOut(Player player) {
        return state.getDeck().size() == 0 && player.getHand().isEmpty();
    }
}
