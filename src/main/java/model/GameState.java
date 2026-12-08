package model;

import java.util.ArrayList;
import java.util.List;

public class GameState {

    private final List<Player> players;
    private final Deck deck;
    private final Suit trumpSuit;
    private final List<Card> discardPile;
    private final List<Card> tableCards;

    public GameState(List<Player> players, Deck deck, Suit trumpSuit, List<Card> discardPile) {
        this.players = new ArrayList<>(players);
        this.deck = deck;
        this.trumpSuit = trumpSuit;
        this.discardPile = new ArrayList<>(discardPile);
        this.tableCards = new ArrayList<>();
    }

    /**
     * Возвращает список игроков
     *
     * @return список игроков
     */
    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    /**
     * Возвращает общую колоду карт
     *
     * @return колоду
     */
    public Deck getDeck() {
        return deck;
    }

    /**
     * Возвращает козырную масть
     *
     * @return козырь
     */
    public Suit getTrumpSuit() {
        return trumpSuit;
    }

    /**
     * Возвращает список отбитых карт
     *
     * @return стопка сброса
     */
    public List<Card> getDiscardPile() {
        return List.copyOf(discardPile);
    }

    /**
     * Возвращает список карт, которые в данный момент на столе
     *
     * @return список карт на столе
     */
    public List<Card> getTableCards() {
        return List.copyOf(tableCards);
    }
}