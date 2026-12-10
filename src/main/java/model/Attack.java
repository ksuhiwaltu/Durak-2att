package model;

/**
 * Представляет атаку в игре, состоящую из атакующей
 * карты и, при наличии, защищающей карты
 */
public class Attack {
    private final Card attackingCard;
    private Card defendingCard;

    public Attack(Card attackingCard) {
        this.attackingCard = attackingCard;
    }

    /**
     * Возвращает атакующую карту
     *
     * @return атакующая карта
     */
    public Card getAttackingCard() {
        return attackingCard;
    }

    /**
     * Возвращает защищающуюся карту
     *
     * @return защищающаяся карта
     */
    public Card getDefendingCard() {
        return defendingCard;
    }

    /**
     * Устанавливает карту, которой отбились
     *
     * @param defendingCard защищающаяся карта
     */
    public void setDefendingCard(Card defendingCard) {
        this.defendingCard = defendingCard;
    }

    /**
     * Проверяет, была ли атакующая карта отбита
     *
     * @return true, если атака отбита
     */
    public boolean isDefended() {
        return defendingCard != null;
    }
}
