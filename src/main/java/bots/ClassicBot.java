package bots;

import mechanics.MoveValidator;
import model.Attack;
import model.Card;
import model.Player;

import java.util.List;

/**
 * Бот, использующий стратегию подкидного дурака
 * Не выполняет перевод
 */
public class ClassicBot extends AbstractBot {

    /**
     * Создает бота подкидного дурака
     *
     * @param moveValidator объект проверки допустимости ходов
     */
    public ClassicBot(MoveValidator moveValidator) {
        super(moveValidator);
    }

    /**
     * Бот не использует возможность перевода атаки
     *
     * @param defender защищающийся игрок
     * @param attacks список атак на столе
     * @return всегда null
     */
    @Override
    public Card chooseCardToTransfer(Player defender, List<Attack> attacks) {
        return null;
    }
}
