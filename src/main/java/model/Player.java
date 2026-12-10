package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Представляет игрока, хранящего имя и карты на руке
 */
public class Player {

    private final String name;
    private final List<Card> hand;

    public  Player(String name, List<Card> hand) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя игрока не должно быть пустым");
        }

        if (hand == null || hand.stream().anyMatch(card -> card == null)) {
            throw new IllegalArgumentException("Список карт некорректен");
        }

        this.name = name;
        this.hand = new ArrayList<>(hand);
    }

    /**
     * Возвращает имя игрока
     *
     * @return имя игрока
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает карты игрока
     *
     * @return карты игрока
     */
    public List<Card> getHand() {
        return List.copyOf(hand);
    }

    /**
     * Добавляет карту игроку
     *
     * @param card карта, которую добавили игроку
     */
    public void addCard(Card card) {
        hand.add(card);
    }

    /**
     * Удаляет карту игрока
     *
     * @param card карта, которую удаляют у игрока
     */
    public void removeCard(Card card) {
        hand.remove(card);
    }
}
