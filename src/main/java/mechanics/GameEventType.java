package mechanics;

/**
 * Перечисляет типы событий, которые могут происходить во время игры.
 */
public enum GameEventType {
    ATTACK,
    DEFEND,
    THROW_CARD,
    TRANSFER,
    ROUND_DISCARDED,
    ROUND_TAKEN,
    PLAYER_OUT,
    GAME_OVER
}
