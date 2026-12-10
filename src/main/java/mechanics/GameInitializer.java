package mechanics;

import model.*;

import java.util.List;
import java.util.Random;

/**
 * Подготавливает новую игру: создаёт и перемешивает колоду,
 * раздаёт карты и определяет начальные роли игроков.
 */
public class GameInitializer {

    private final Random random;

    public GameInitializer(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Генератор случайных чисел не может быть null");
        }
        this.random = random;
    }

    /**
     * Проверяет количество игроков
     *
     * @param players список игроков для проверки
     */
    public void validatePlayersCount(List<Player> players) {
        if (players == null) {
            throw new IllegalArgumentException("Список игроков не может быть null");
        }

        int countPlayers = players.size();

        if (countPlayers < 2 || countPlayers > 6) {
            throw new IllegalArgumentException("Неверное количество игроков");
        }

        if (players.stream().anyMatch(player -> player == null)) {
            throw new IllegalArgumentException("Список не должен содержать null");
        }
    }

    /**
     * Возвращает новую колоду с перемешанными картами
     *
     * @return новая перемешанная колода
     */
    public Deck newDeck() {
        Deck deck = new Deck();
        deck.shuffle(random);

        return deck;
    }

    /**
     * Раздает карты игрокам по 6 штук
     *
     * @param players список игроков, которым раздаются карты
     * @param deck общая колода, из которой берутся карты
     */
    public void dealCards(List<Player> players, Deck deck) {

        if (players == null || deck == null || players.stream().anyMatch(player -> player == null)) {
            throw new IllegalArgumentException("Игроки и колода не могут быть null или содержать null");
        }

        for (int i = 0; i < 6; i++) {
            for (Player player : players) {
                player.addCard(deck.takeTopCard());
            }
        }
    }

    /**
     * Определяет козырную масть по нижней карте колоды
     *
     * @param deck колода карт
     * @return козырная масть
     */
    public Suit determineTrumpSuit(Deck deck) {

        if (deck == null || deck.size() == 0) {
            throw new IllegalArgumentException("Колода не может быть null или пустой");
        }

        Card trumpCard = deck.peekBottomCard();
        return trumpCard.suit();
    }

    /**
     * Подготавливает новую игру
     *
     * @param players список игроков
     * @return начальное состояние подготовленной игры
     */
    public GameState initialize(List<Player> players) {
        validatePlayersCount(players);

        Deck deck = newDeck();
        Suit trumpSuit = determineTrumpSuit(deck);

        dealCards(players, deck);

        int attackerIndex = determineFirstAttacker(players, trumpSuit);
        int defenderIndex = (attackerIndex + 1) % players.size();
        int maxAttacks = players.get(defenderIndex).getHand().size();

        return new GameState(players, deck, trumpSuit, attackerIndex, defenderIndex, maxAttacks);
    }

    /**
     * Определяет первого атакующего и возвращает его индекс
     *
     * @param players все игроки
     * @param trumpSuit козырная масть
     * @return индекс первого атакующего
     */
    public int determineFirstAttacker(List<Player> players, Suit trumpSuit) {

        if (players == null || players.isEmpty() || trumpSuit == null) {
            throw new IllegalArgumentException("Некорректный список игроков или козырная масть");
        }

        int firstAttackerIndex = 0;
        int minTrumpValue = Integer.MAX_VALUE;

        for (int i = 0; i < players.size(); i++) {
            for (Card card : players.get(i).getHand()) {

                if (card.suit() == trumpSuit && (card.rank().getValue() < minTrumpValue)) {
                    minTrumpValue = card.rank().getValue();
                    firstAttackerIndex = i;
                }
            }
        }
        return firstAttackerIndex;
    }
}