package storage;

import model.*;

import java.util.List;

/**
 * Снимок текущего состояния игры
 *
 * @param players игроки
 * @param deck колода
 * @param trumpSuit козырная карта
 * @param attacks атаки
 * @param discardPile стопка сброса
 * @param attackerIndex
 * @param defenderIndex
 * @param maxAttacks максимальное количество атак
 * @param transferred возможен ли перевод
 */
public record GameSnapshot(
        List<PlayerSnapshot> players,
        List<Card> deck,
        Suit trumpSuit,
        List<AttackSnapshot> attacks,
        List<Card> discardPile,
        int attackerIndex,
        int defenderIndex,
        int maxAttacks,
        boolean transferred
) {

    public GameSnapshot {
        players = List.copyOf(players);
        deck = List.copyOf(deck);
        attacks = List.copyOf(attacks);
        discardPile = List.copyOf(discardPile);
    }

    /**
     *  Создает снимок текущего состояния игры
     *
     * @param state состояние игры
     * @return снимок состояния
     */
    public static GameSnapshot fromState(GameState state) {
        return new GameSnapshot(
                state.getPlayers().stream().map(PlayerSnapshot::fromPlayer).toList(),

                state.getDeck().getCards(),
                state.getTrumpSuit(),

                state.getAttacks().stream().map(AttackSnapshot::fromAttack).toList(),

                state.getDiscardPile(),
                state.getAttackerIndex(),
                state.getDefenderIndex(),
                state.getMaxAttacks(),
                state.isTransferred()
        );
    }

    public GameState toState() {
        List<Player> restoredPlayers = players.stream()
                .map(PlayerSnapshot::toPlayer)
                .toList();

        List<Attack> restoredAttacks = attacks.stream().map(AttackSnapshot::toAttack).toList();

        Deck restoredDeck = new Deck(deck);

        return new GameState(
                restoredPlayers,
                restoredDeck,
                trumpSuit,
                attackerIndex,
                defenderIndex,
                maxAttacks,
                restoredAttacks,
                discardPile,
                transferred
        );
    }
}