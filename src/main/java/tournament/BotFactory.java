package tournament;

import bots.BotStrategy;
import bots.ClassicBot;
import bots.TransferBot;
import bots.SmartTransferBot;
import mechanics.MoveValidator;
import model.GameState;

/**
 * Создает игровые стратегии ботов в зависимости
 * от выбранного типа
 */
public final class BotFactory {

    private BotFactory() {
    }

    /**
     * Создает бота указанного типа
     *
     * @param type тип бота
     * @param state текущее состояние игры
     * @return стратегия игрового бота
     */
    public static BotStrategy createBot(BotType type, GameState state) {

        if (type == null || state == null) {
            throw new IllegalArgumentException("Тип бота и состояние игры не могут быть null");
        }

        MoveValidator validator = new MoveValidator(state);

        return switch (type) {
            case CLASSIC -> new ClassicBot(validator);
            case TRANSFER -> new TransferBot(validator);
            case SMART_TRANSFER -> new SmartTransferBot(validator, state);
        };
    }
}