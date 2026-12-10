package mechanics;

import model.GameState;
import model.Player;

import java.util.List;

/**
 * Определяет условия завершения игры и выбытия игроков,
 * а также позволяет определить проигравшего
 */
public class GameFinisher {

    private final GameState state;

    public GameFinisher(GameState state) {
        this.state = state;
    }

    /**
     * Проверяет, выбыл ли игрок из игры
     *
     * @param player игрок для проверки
     * @return true, когда колода и рука игрока пусты
     */
    public boolean isPlayerOut(Player player) {
        return state.getDeck().size() == 0 && player.getHand().isEmpty();
    }

    /**
     * Проверяет, закончилась ли игра
     *
     * @return true, если в игре остался только один игрок с картами
     */
    public boolean isGameOver() {

        if (state.getDeck().size() > 0) {
            return false;
        }

        int playersInGame = 0;

        for (Player player : state.getPlayers()) {
            if (!player.getHand().isEmpty()) {
                playersInGame++;
            }
        }

        return playersInGame <= 1;
    }

    /**
     * Определяет последнего игрока, у которого остались карты
     *
     * @return проигравший игрок
     */
    public Player getLoser() {

        if (!isGameOver()) {
            throw new IllegalStateException("Игра еще не закончилась");
        }

        List<Player> playersInGame = state.getPlayers().stream().filter(player -> !player.getHand().isEmpty()).toList();

        if (playersInGame.size() != 1) {
            throw new IllegalStateException("Не удалось определить проигравшего");
        }

        return playersInGame.get(0);
    }
}
