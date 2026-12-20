package bots;

import model.Attack;
import model.Card;
import model.Player;

import java.util.List;


/**
 * Определяет стратегию поведения бота
 */
public interface BotStrategy {

    /**
     * Выбирает карту для атаки
     *
     * @param attacker атакующий
     * @return выбранная карта или null, если рука пуста
     */
    Card chooseCardToAttack(Player attacker);

    /**
     * Выбирает карту для защиты
     *
     * @param defender защищающийся
     * @param attackingCard атакующая карта
     * @return подходящая карта или null, если отбиться нечем
     */
    Card chooseCardToDefend(Player defender, Card attackingCard);

    /**
     * Выбирает карту для перевода атаки
     *
     * @param defender защищающийся
     * @param attacks список атак на столе
     * @return карта для перевода или null, если бот не переводит
     */
    Card chooseCardToTransfer(Player defender, List<Attack> attacks);

    /**
     * Выбирает карту для подкидывания
     *
     * @param player игрок, подкидывающий карту
     * @param attacks список атак на столе
     * @return подходящая карта или null
     */
    Card chooseCardToThrow(Player player, List<Attack> attacks);
}
