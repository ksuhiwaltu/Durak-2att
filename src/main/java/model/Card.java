package model;
/**
 * Представляет игральную карту с мастью и достоинством
 *
 * @param suit масть карты
 * @param rank достоинство карты
 */
public record Card(Suit suit, Rank rank) {
}
