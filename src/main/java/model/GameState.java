package model;

import java.util.ArrayList;
import java.util.List;

public class GameState {

    private final List<Player> players;
    private final Deck deck;
    private final Suit trumpSuit;
    private final List<Attack> attacks;
    private final List<Card> discardPile;
    private int attackerIndex;
    private int defenderIndex;
    private int maxAttacks;
    private boolean transferred;

    public GameState(List<Player> players, Deck deck, Suit trumpSuit, int attackerIndex, int defenderIndex, int maxAttacks) {
        this.players = new ArrayList<>(players);
        this.deck = deck;
        this.trumpSuit = trumpSuit;
        this.attacks = new ArrayList<>();
        this.discardPile = new ArrayList<>();
        this.attackerIndex = attackerIndex;
        this.defenderIndex = defenderIndex;
        this.maxAttacks = maxAttacks;

    }

    /**
     * Возвращает список игроков
     *
     * @return список игроков
     */
    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    /**
     * Возвращает общую колоду карт
     *
     * @return колоду
     */
    public Deck getDeck() {
        return deck;
    }

    /**
     * Возвращает козырную масть
     *
     * @return козырь
     */
    public Suit getTrumpSuit() {
        return trumpSuit;
    }

    /**
     * Возвращает список карт, которые в данный момент на столе
     *
     * @return список карт на столе
     */
    public List<Attack> getAttacks() {
        return List.copyOf(attacks);
    }

    /**
     * Возвращает список сброшенных карт
     *
     * @return копия списка сброшенных карт
     */
    public List<Card> getDiscardPile() {
        return List.copyOf(discardPile);
    }

    /**
     * Возвращает индекс атакующего игрока
     *
     * @return индекс атакующего игрока
     */
    public int getAttackerIndex() {
        return attackerIndex;
    }

    /**
     * Устанавливает атакующего
     *
     * @param attackerIndex индекс атакующего
     */
    public void setAttackerIndex(int attackerIndex) {
        this.attackerIndex = attackerIndex;
    }

    /**
     * Возвращает индекс защищающегося игрока
     *
     * @return индекс защищающегося игрока
     */
    public int getDefenderIndex() {
        return defenderIndex;
    }

    /**
     * Устанавливает индекс защищающегося игрока
     *
     * @param defenderIndex индекс защищающегося игрока
     */
    public void setDefenderIndex(int defenderIndex) {
        this.defenderIndex = defenderIndex;
    }

    /**
     * Возвращает максимальное количество атак в текущем раунде
     *
     * @return максимальное количество атак
     */
    public int getMaxAttacks() {
        return maxAttacks;
    }

    /**
     * Устанавливает максимальное количество атак в текущем раунде
     *
     * @param maxAttacks максимальное количество атак
     */
    public void setMaxAttacks(int maxAttacks) {
        this.maxAttacks = maxAttacks;
    }

    /**
     * Проверяет, был ли выполнен перевод в текущем раунде
     *
     * @return true, если ход был переведён
     */
    public boolean isTransferred() {
        return transferred;
    }

    /**
     * Устанавливает признак перевода в текущем раунде
     *
     * @param transferred true, если перевод выполнен
     */
    public void setTransferred(boolean transferred) {
        this.transferred = transferred;
    }

    /**
     * Добавляет новую атаку на стол
     *
     * @param attack новая атака
     */
    public void addAttack(Attack attack) {
        attacks.add(attack);
    }

    /**
     * Очищает список атак на столе
     */
    public void clearAttacks() {
        attacks.clear();
    }

    /**
     * Перемещает все карты со стола в сброс
     */
    public void discardAttacks() {
        for (Attack attack : attacks) {
            discardPile.add(attack.getAttackingCard());

            if (attack.isDefended()) {
                discardPile.add(attack.getDefendingCard());
            }
        }
        clearAttacks();
    }

    /**
     * Перемещает все карты со стола в руку защищающегося игрока
     * После переноса очищает список атак
     */
    public void takeAttacksByDefender() {

        Player defender = players.get(defenderIndex);

        for (Attack attack : attacks) {
            defender.addCard(attack.getAttackingCard());

            if (attack.isDefended()) {
                defender.addCard(attack.getDefendingCard());
            }
        }

        clearAttacks();
    }
}