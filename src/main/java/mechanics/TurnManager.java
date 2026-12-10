package mechanics;

import model.GameState;
import model.Player;

import java.util.List;

public class TurnManager {

    private final GameState state;
    private final GameFinisher gameFinisher;

    public TurnManager(GameState state) {
        this.state = state;
        this.gameFinisher = new GameFinisher(state);
    }

    /**
     * Возвращает индекс следующего игрока по кругу
     *
     * @param currentIndex индекс текущего игрока
     * @return индекс следующего игрока
     */
    public int nextPlayerIndex(int currentIndex) {
        List<Player> players = state.getPlayers();

        for (int i = 0; i < players.size(); i++) {
            currentIndex = (currentIndex + 1) % players.size();

            if (!gameFinisher.isPlayerOut(players.get(currentIndex))) {
                return currentIndex;
            }
        }

        throw new IllegalStateException("Не осталось активных игроков");
    }

    /**
     * Устанавливает нового атакующего и защищающегося после раунда
     *
     * @param defenderTookCards true, если защитник забрал карты
     *                          false, если отбился
     */
    public void updateRoles(boolean defenderTookCards) {

        if (gameFinisher.isGameOver()) {
            return;
        }

        int currentIndex = state.getDefenderIndex();
        int nextPlayer = nextPlayerIndex(currentIndex);

        if (!defenderTookCards && !gameFinisher.isPlayerOut(state.getPlayers().get(currentIndex))) {
            state.setAttackerIndex(currentIndex);
            state.setDefenderIndex(nextPlayer);

        } else {
            state.setAttackerIndex(nextPlayer);
            state.setDefenderIndex(nextPlayerIndex(nextPlayer));
        }
    }
}
