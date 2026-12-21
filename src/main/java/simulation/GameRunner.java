package simulation;

import bots.BotStrategy;
import mechanics.Game;
import model.GameState;
import mechanics.TurnManager;
import model.Attack;
import model.Card;
import model.Player;

import java.util.List;

/**
 * Управляет автоматическим проведением партии
 * между игроками с различными стратегиями
 */
public class GameRunner {

    private final GameState state;
    private final Game game;
    private final List<BotStrategy> bots;
    private final TurnManager turnManager;

    /**
     * Создает объект для проведения партии
     *
     * @param state текущее состояние игры
     * @param bots стратегии игроков в порядке их индексов
     */
    public GameRunner(GameState state, List<BotStrategy> bots) {

        if (state == null || bots == null) {
            throw new IllegalArgumentException("Состояние игры и список ботов не могут быть null");
        }

        if (bots.size() != state.getPlayers().size()) {
            throw new IllegalArgumentException("Количество ботов должно совпадать с количеством игроков");
        }

        if (bots.stream().anyMatch(bot -> bot == null)) {
            throw new IllegalArgumentException("Список ботов не может содержать null");
        }

        this.state = state;
        this.game = new Game(state);
        this.bots = List.copyOf(bots);
        this.turnManager = new TurnManager(state);
    }

    /**
     * Проводит один игровой раунд между ботами
     */
    public void playRound() {

        if (game.isGameOver()) {
            return;
        }

        Player attacker = state.getPlayers().get(state.getAttackerIndex());

        Player defender = state.getPlayers().get(state.getDefenderIndex());

        BotStrategy attackerBot = bots.get(state.getAttackerIndex());
        BotStrategy defenderBot = bots.get(state.getDefenderIndex());

        Card attackingCard = attackerBot.chooseCardToAttack(attacker);

        if (attackingCard == null) {
            throw new IllegalStateException("Атакующий не смог выбрать карту");
        }

        game.attack(attackingCard);

        if (game.isGameOver()) {
            return;
        }

        Card transferCard = defenderBot.chooseCardToTransfer(defender, state.getAttacks());

        if (transferCard != null) {

            int nextDefenderIndex = turnManager.nextPlayerIndex(state.getDefenderIndex());

            Player nextDefender = state.getPlayers().get(nextDefenderIndex);

            if (nextDefender.getHand().size() >= state.getAttacks().size() + 1) {
                game.transferAttack(transferCard);

                if (game.isGameOver()) {
                    return;
                }
            }
        }

        Player currentDefender = state.getPlayers().get(state.getDefenderIndex());

        BotStrategy currentDefenderBot = bots.get(state.getDefenderIndex());

        boolean defenderTookCards = false;

        while (true) {

            Attack nextAttack = state.getAttacks().stream()
                    .filter(attack -> !attack.isDefended())
                    .findFirst()
                    .orElse(null);

            if (nextAttack == null) {
                break;
            }

            Card defendingCard = currentDefenderBot.chooseCardToDefend(
                    currentDefender, nextAttack.getAttackingCard());

            if (defendingCard == null) {
                defenderTookCards = true;
                break;
            }

            game.defend(defendingCard);

            if (game.isGameOver()) {
                return;
            }

            for (int i = 0; i < state.getPlayers().size(); i++) {

                Player player = state.getPlayers().get(i);

                if (player == currentDefender) {
                    continue;
                }

                if (state.getAttacks().size() >= state.getMaxAttacks()) {
                    break;
                }

                BotStrategy playerBot = bots.get(i);

                Card cardToThrow = playerBot.chooseCardToThrow(
                        player, state.getAttacks());

                if (cardToThrow != null) {
                    game.throwCard(player, cardToThrow);

                    if (game.isGameOver()) {
                        return;
                    }
                }
            }
        }

        game.completeRound(defenderTookCards);
    }

    /**
     * Проводит игровую партию до ее завершения
     *
     * @return проигравший игрок
     */
    public Player playGame() {

        while (!game.isGameOver()) {
            playRound();
        }

        return game.getLoser();
    }

    /**
     * Возвращает объект текущей игры
     *
     * @return текущая игра
     */
    public Game getGame() {
        return game;
    }
}