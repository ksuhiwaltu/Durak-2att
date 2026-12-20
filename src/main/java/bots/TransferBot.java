package bots;

import mechanics.MoveValidator;
import model.Attack;
import model.Card;
import model.Player;

import java.util.List;

/**
 * Бот, выполняющий перевод атаки
 * при наличии подходящей карты
 */
public class TransferBot extends AbstractBot {

    /**
     * Создает бота переводного дурака
     *
     * @param moveValidator объект проверки допустимости ходов
     */
    public TransferBot(MoveValidator moveValidator) {
        super(moveValidator);
    }

    /**
     * Выбирает первую подходящую карту для перевода атаки
     *
     * @param defender защищающийся игрок
     * @param attacks список атак на столе
     * @return карта для перевода или null, если перевод невозможен
     */
    @Override
    public Card chooseCardToTransfer(Player defender, List<Attack> attacks) {

        for (Card card : defender.getHand()) {
            if (moveValidator.canTransferCard(card, attacks)) {
                return card;
            }
        }

        return null;
    }
}
