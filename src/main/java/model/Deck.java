package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Представляет колоду из 36 игральных карт
 * Поддерживает перемешивание, извлечение и просмотр карт
 */
public class Deck {

    private final List<Card> cards = new ArrayList<>();

    public Deck() {

        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                Card card = new Card(suit, rank);

                cards.add(card);
            }
        }
    }

    /**
     * Восстанавливает колоду из сохраненного списка карт
     *
     * @param cards список оставшихся карт в колоде
     */
    public Deck(List<Card> cards) {
        if (cards == null || cards.stream().anyMatch(card -> card == null)) {
            throw new IllegalArgumentException("Некорректный список карт");
        }

        this.cards.addAll(cards);
    }

    /**
     * Возвращает количество карт в колоде.
     *
     * @return количество карт в колоде
     */
    public int size() {
        return cards.size();
    }

    /**
     * Возвращает верхнюю карту, удаляя ее из колоды.
     *
     * @return верхнюю карту
     */
    public Card takeTopCard() {

        if (cards.isEmpty()) {
            throw new IllegalStateException("Колода пуста");
        }

        Card topCard = cards.remove(cards.size() - 1);

        return topCard;
    }

    /**
     * Перемешивает карты в колоде
     *
     * @param random генератор случайных чисел для перемешивания
     */
    public void shuffle(Random random) {

        if (random == null) {
            throw new IllegalArgumentException("Генератор случайных чисел не должен быть null");
        }

        Collections.shuffle(cards, random);
    }

    /**
     * Возвращает нижнюю карту колоды, не удаляя её
     *
     * @return нижняя карта колоды
     */
    public Card peekBottomCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Колода пуста");
        }

        return cards.get(0);
    }

    /**
     * Возвращает оставшиеся карты колоды в текущем порядке
     *
     * @return копия списка карт
     */
    public List<Card> getCards() {
        return List.copyOf(cards);
    }
}