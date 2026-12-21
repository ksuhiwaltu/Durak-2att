package storage;

import mechanics.Game;
import model.GameState;
import model.Player;

/**
 * Воспроизводит игровую партию по сохраненному журналу
 */
public class GameReplayer {

    /**
     * Восстанавливает начальное состояние игры
     * и последовательно воспроизводит игровые действия
     *
     * @param journal журнал партии
     * @return состояние игры после воспроизведения
     */
    public GameState replay(GameJournal journal) {

        GameState state = journal.initialState().toState();

        Game game = new Game(state);

        for (GameEventSnapshot event : journal.events()) {

            switch (event.type()) {
                case ATTACK -> game.attack(event.card());
                case DEFEND -> game.defend(event.card());
                case TRANSFER -> game.transferAttack(event.card());
                case THROW_CARD -> {
                    Player player = state.getPlayers().get(event.playerIndex());
                    game.throwCard(player, event.card());
                }

                case ROUND_TAKEN -> game.completeRound(true);
                case ROUND_DISCARDED -> game.completeRound(false);

                case PLAYER_OUT, GAME_OVER -> {
                }
            }
        }
        return state;
    }
}
