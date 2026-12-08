package model;

import java.util.ArrayList;
import java.util.List;

public class Player {

    private final String name;
    private final List<Card> hand;

    public  Player(String name, List<Card> hand) {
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
