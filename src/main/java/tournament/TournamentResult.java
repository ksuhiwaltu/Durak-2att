package tournament;

/**
 * Хранит результаты турнира между двумя стратегиями ботов
 *
 * @param firstBot тип первого бота
 * @param secondBot тип второго бота
 * @param firstWins количество побед первого бота
 * @param secondWins количество побед второго бота
 */
public record TournamentResult(
        BotType firstBot,
        BotType secondBot,
        int firstWins,
        int secondWins
) {

    public TournamentResult {
        if (firstBot == null || secondBot == null) {
            throw new IllegalArgumentException("Типы ботов не могут быть null");
        }

        if (firstWins < 0 || secondWins < 0) {
            throw new IllegalArgumentException("Количество побед не может быть отрицательным");
        }
    }

    /**
     * Возвращает количество проведенных партий
     *
     * @return общее количество партий
     */
    public int totalGames() {
        return firstWins + secondWins;
    }

    /**
     * Вычисляет процент побед первого бота
     *
     * @return процент побед первого бота
     */
    public double firstWinPercentage() {
        if (totalGames() == 0) {
            return 0.0;
        }

        return firstWins * 100.0 / totalGames();
    }

    /**
     * Вычисляет процент побед второго бота
     *
     * @return процент побед второго бота
     */
    public double secondWinPercentage() {
        if (totalGames() == 0) {
            return 0.0;
        }

        return secondWins * 100.0 / totalGames();
    }
}