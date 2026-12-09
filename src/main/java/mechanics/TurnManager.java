package mechanics;

import model.GameState;

public class TurnManager {

    private final GameState state;

    public TurnManager(GameState state) {
        this.state = state;
    }

    /**
     * Возвращает индекс следующего игрока по кругу
     *
     * @param currentIndex индекс текущего игрока
     * @return индекс следующего игрока
     */
    public int nextPlayerIndex(int currentIndex) {
        return (currentIndex + 1) % state.getPlayers().size();
    }

    /**
     * Устанавливает нового атакующего и защищающегося после раунда
     *
     * @param defenderTookCards true, если защитник забрал карты
     *                          false, если отбился
     */
    public void updateRoles(boolean defenderTookCards) {

        int currentIndex = state.getDefenderIndex();
        int nextPlayer = nextPlayerIndex(currentIndex);

        if (!defenderTookCards) {

            state.setAttackerIndex(currentIndex);
            state.setDefenderIndex(nextPlayer);

        } else {

            state.setAttackerIndex(nextPlayer);
            state.setDefenderIndex(nextPlayerIndex(nextPlayer));
        }
    }
}
