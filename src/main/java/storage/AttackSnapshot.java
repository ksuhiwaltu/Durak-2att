package storage;

import model.Attack;
import model.Card;

/**
 * Снимок состояния атаки
 *
 * @param attackingCard атакующая карта
 * @param defendingCard карта защиты
 */
public record AttackSnapshot(Card attackingCard, Card defendingCard) {
    /**
     * Создает снимок атаки
     *
     * @param attack атака
     * @return снимок атаки
     */
    public static AttackSnapshot fromAttack(Attack attack) {
        return new AttackSnapshot(attack.getAttackingCard(), attack.getDefendingCard());
    }

    /**
     *  Восстанавливает атаку из снимка
     *
     * @return восстановленная атака
     */
    public Attack toAttack() {
        Attack attack = new Attack(attackingCard);

        if (defendingCard != null) {
            attack.setDefendingCard(defendingCard);
        }

        return attack;
    }
}