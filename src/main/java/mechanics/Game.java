package mechanics;

import model.Attack;
import model.Card;
import model.GameState;
import model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Управляет игровым процессом: выполняет ходы игроков,
 * проверяет допустимость действий и формирует игровые события.
 */
public class Game {

    private final GameState state;
    private final TurnManager turnManager;
    private final MoveValidator moveValidator;
    private final GameFinisher gameFinisher;
    private final List<GameEvent> events;

    public Game(GameState state) {

        if (state == null) {
            throw new IllegalArgumentException("Состояние игры не может быть null");
        }

        this.state = state;
        this.turnManager = new TurnManager(state);
        this.moveValidator  = new MoveValidator(state);
        this.gameFinisher = new GameFinisher(state);
        this.events = new ArrayList<>();
    }

    private void checkGameNotOver() {
        if (gameFinisher.isGameOver()) {
            throw new IllegalStateException("Игра уже закончилась");
        }
    }
    /**
     * Позволяет совершить атаку
     *
     * @param card карта, которой атакуют
     */
    public void attack(Card card) {

        checkGameNotOver();

        if (card == null) {
            throw new IllegalArgumentException("Карта не может быть null");
        }

        if (!state.getAttacks().isEmpty()) {
            throw new IllegalStateException("На столе уже есть атаки");
        }

        Player attacker = state.getPlayers().get(state.getAttackerIndex());

        if (!moveValidator.hasCard(attacker, card)) {
            throw new IllegalArgumentException("У игрока нет такой карты");
        }

        attacker.removeCard(card);

        Attack attack = new Attack(card);
        state.addAttack(attack);

        events.add(new GameEvent(GameEventType.ATTACK, attacker, card));
    }

    /**
     * Позволяет отбить атаку
     *
     * @param card карта, которой отбиваются
     */
    public void defend(Card card) {

        checkGameNotOver();

        if (card == null) {
            throw new IllegalArgumentException("Карта не может быть null");
        }

        Attack targetAttack = null;

        Player defender = state.getPlayers().get(state.getDefenderIndex());

        for (Attack attack : state.getAttacks()) {
            if (!attack.isDefended()) {
                targetAttack = attack;
                break;
            }
        }

        if (targetAttack == null) {
            throw new IllegalArgumentException("Нет атаки, которую нужно отбить");
        }

        if (!moveValidator.hasCard(defender, card)) {
            throw new IllegalArgumentException("У игрока нет такой карты");
        }

        if (!moveValidator.canBeat(targetAttack.getAttackingCard(), card)) {
            throw new IllegalArgumentException("Этой картой нельзя отбиться");
        }

        targetAttack.setDefendingCard(card);

        defender.removeCard(card);

        events.add(new GameEvent(GameEventType.DEFEND, defender, card));
    }

    /**
     * Позволяет игроку подкинуть карту на стол.
     *
     * @param player игрок, который подкидывает карту
     * @param card карта, которую хотят подкинуть
     */
    public void throwCard(Player player, Card card) {

        checkGameNotOver();

        if (player == null) {
            throw new IllegalArgumentException("Игрок не может быть null");
        }

        if (!state.getPlayers().contains(player)) {
            throw new IllegalArgumentException("Игрок не участвует в этой игре");
        }

        if (player == state.getPlayers().get(state.getDefenderIndex())) {
            throw new IllegalArgumentException("Защитник не может подкидывать карты");
        }

        if (card == null) {
            throw new IllegalArgumentException("Карта не может быть null");
        }

        if (state.getAttacks().isEmpty()) {
            throw new IllegalStateException("Нет карт, к которым можно подкинуть");
        }

        if (!moveValidator.hasCard(player, card)) {
            throw new IllegalArgumentException("У игрока нет такой карты");
        }

        if (!moveValidator.canThrowCard(card, state.getAttacks())) {
            throw new IllegalArgumentException("Нельзя подкинуть карту такого достоинства");
        }

        if (state.getAttacks().size() >= state.getMaxAttacks()) {
            throw new IllegalArgumentException("Достигнуто максимальное количество атак");
        }

        player.removeCard(card);
        state.addAttack(new Attack(card));

        events.add(new GameEvent(GameEventType.THROW_CARD, player, card));
    }

    /**
     * Переводит ход следующему игроку
     *
     * @param card карта, которой выполняется перевод
     */
    public void transferAttack(Card card) {
        checkGameNotOver();

        if (card == null) {
            throw new IllegalArgumentException("Карта не может быть null");
        }

        List<Attack> attacks = state.getAttacks();

        if (attacks.isEmpty()) {
            throw new IllegalStateException("На столе нет атак для перевода");
        }

        if (allAttacksDefended()) {
            throw new IllegalStateException("Все атаки уже отбиты");
        }

        Player defender = state.getPlayers().get(state.getDefenderIndex());

        if (attacks.stream().anyMatch(Attack::isDefended)) {
            throw new IllegalStateException("Защитник уже начал отбиваться");
        }

        if (!moveValidator.hasCard(defender, card)) {
            throw new IllegalArgumentException("У защитника нет такой карты");
        }

        if (!moveValidator.canTransferCard(card, attacks)) {
            throw new IllegalArgumentException("Этой картой нельзя перевести ход");
        }

        int nextDefenderIndex = turnManager.nextPlayerIndex(state.getDefenderIndex());

        Player nextDefender = state.getPlayers().get(nextDefenderIndex);

        if (nextDefender.getHand().size() < attacks.size() + 1) {
            throw new IllegalStateException("Следующий игрок не может принять перевод");
        }

        defender.removeCard(card);
        state.addAttack(new Attack(card));

        state.setAttackerIndex(state.getDefenderIndex());
        state.setDefenderIndex(nextDefenderIndex);
        state.setMaxAttacks(nextDefender.getHand().size());

        state.setTransferred(true);

        events.add(new GameEvent(GameEventType.TRANSFER, defender, card));
    }

    /**
     * Проверяет, все ли атаки были отбиты
     *
     * @return true, если все атаки отбиты
     */
    public boolean allAttacksDefended() {

        for (Attack attack : state.getAttacks()) {
            if (!attack.isDefended()) {
                return false;
            }
        }

        return true;
    }

    /**
     * Добавляет каждому игроку недостающие карты
     */
    public void drawCards() {

        List<Player> players = state.getPlayers();
        int startIndex = state.getAttackerIndex();

        for (int i = 0; i < players.size(); i++) {
            int playerIndex = (startIndex + i) % players.size();
            Player player = players.get(playerIndex);

             int missingCards = 6 - player.getHand().size();

            while (missingCards > 0 && state.getDeck().size() > 0) {

                player.addCard(state.getDeck().takeTopCard());
                missingCards -= 1;
            }
        }
    }

    /**
     * Завершает раунд, определяя куда отправляются карты,
     * раздает недостающие карты и обновляет роли.
     *
     * @param defenderTookCards true, если игрок забирает карты
     *                          false, если отбивает
     */
    public void completeRound(boolean defenderTookCards) {

        if (state.getAttacks().isEmpty()) {
            throw new IllegalStateException("На столе нет карт для завершения раунда");
        }

        if (defenderTookCards && allAttacksDefended()) {
            throw new IllegalStateException("Нельзя забрать карты после полного отбоя");
        }

        if (!defenderTookCards && !allAttacksDefended()) {
            throw new IllegalStateException("Не все атаки отбиты");
        }

        Player defender = state.getPlayers().get(state.getDefenderIndex());

        if (defenderTookCards) {
            state.takeAttacksByDefender();
            events.add(new GameEvent(GameEventType.ROUND_TAKEN, defender, null));
        } else {
            state.discardAttacks();
            events.add(new GameEvent(GameEventType.ROUND_DISCARDED, defender, null));
        }

        turnManager.updateRoles(defenderTookCards);
        state.setTransferred(false);

        drawCards();

        for (Player player : state.getPlayers()) {

            if (gameFinisher.isPlayerOut(player) && events.stream().noneMatch(event -> event.getType() == GameEventType.PLAYER_OUT && event.getPlayer() == player)) {
                events.add(new GameEvent(GameEventType.PLAYER_OUT, player, null));
            }
        }

        if (gameFinisher.isGameOver()) {
            Player loser = state.getPlayers().stream().filter(player -> !player.getHand().isEmpty()).findFirst().orElse(null);

            events.add(new GameEvent(GameEventType.GAME_OVER, loser, null));
            return;
        }

        state.setMaxAttacks(state.getPlayers().get(state.getDefenderIndex()).getHand().size());
    }

    /**
     * Проверяет, выбыл ли игрок из игры
     *
     * @param player игрок для проверки
     * @return true, если игрок выбыл
     */
    public boolean isPlayerOut(Player player) {
        return gameFinisher.isPlayerOut(player);
    }

    /**
     * Проверяет, закончилась ли игра
     *
     * @return true, если игра закончилась
     */
    public boolean isGameOver() {
        return gameFinisher.isGameOver();
    }

    /**
     * Возвращает проигравшего игрока
     *
     * @return проигравший игрок
     */
    public Player getLoser() {
        return gameFinisher.getLoser();
    }

    /**
     * Возвращает список накопленных игровых событий
     *
     * @return копия списка событий
     */
    public List<GameEvent> getEvents() {
        return List.copyOf(events);
    }
}
