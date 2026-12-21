package bots;

import mechanics.MoveValidator;
import mechanics.TurnManager;
import model.Attack;
import model.Card;
import model.GameState;
import model.Player;

import java.util.List;

/**
 * Бот, оценивающий выгодность перевода атаки
 * и стремящийся экономить козырные карты
 */
public class SmartTransferBot extends AbstractBot {

    private final GameState state;
    private final TurnManager turnManager;

    /**
     * Создает бота со стратегией выгодного перевода
     *
     * @param moveValidator объект проверки допустимости ходов
     * @param state текущее состояние игры
     */
    public SmartTransferBot(MoveValidator moveValidator, GameState state) {
        super(moveValidator);
        this.state = state;
        this.turnManager = new TurnManager(state);
    }

    /**
     * Выбирает карту для перевода с учетом выгодности действия
     *
     * @param defender защищающийся игрок
     * @param attacks список атак на столе
     * @return карта для перевода или null
     */
    @Override
    public Card chooseCardToTransfer(Player defender, List<Attack> attacks) {

        if (attacks.isEmpty() || attacks.stream().anyMatch(Attack::isDefended)) {
            return null;
        }

        int nextDefenderIndex = turnManager.nextPlayerIndex(state.getDefenderIndex());

        Player nextDefender = state.getPlayers().get(nextDefenderIndex);

        if (nextDefender.getHand().size() < attacks.size() + 1) {
            return null;
        }

        Card transferCard = null;

        for (Card card : defender.getHand()) {
            if (moveValidator.canTransferCard(card, attacks)) {

                if (card.suit() != state.getTrumpSuit()) {
                    transferCard = card;
                    break;
                }

                transferCard = card;
            }
        }

        if (transferCard == null) {
            return null;
        }

        Card attackingCard = attacks.get(0).getAttackingCard();

        Card defendingCard = chooseCardToDefend(defender, attackingCard);

        if (defendingCard == null) {
            return transferCard;
        }

        if (transferCard.suit() != state.getTrumpSuit() && (defendingCard.suit() == state.getTrumpSuit() || attacks.size() > 1)) {
            return transferCard;
        }

        return null;
    }

    /**
     * Выбирает карту для защиты, отдавая предпочтение
     * некозырным картам
     *
     * @param defender защищающийся игрок
     * @param attackingCard атакующая карта
     * @return карта для защиты или null
     */
    @Override
    public Card chooseCardToDefend(Player defender, Card attackingCard) {

        Card trumpCard = null;

        for (Card card : defender.getHand()) {

            if (moveValidator.canBeat(attackingCard, card)) {

                if (card.suit() != state.getTrumpSuit()) {
                    return card;
                }

                if (trumpCard == null) {
                    trumpCard = card;
                }
            }
        }

        return trumpCard;
    }
}
