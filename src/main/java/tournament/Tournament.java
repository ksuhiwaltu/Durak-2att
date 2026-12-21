package tournament;

import bots.BotStrategy;
import mechanics.GameInitializer;
import model.GameState;
import model.Player;
import simulation.GameRunner;

import java.util.List;
import java.util.Random;
import java.util.ArrayList;
import java.util.concurrent.*;

/**
 * Организует проведение турниров между стратегиями ботов.
 */
public class Tournament {

    /**
     * Проводит одну партию между двумя ботами.
     *
     * @param firstBot тип первого бота
     * @param secondBot тип второго бота
     * @param seed начальное значение генератора случайных чисел
     * @return true, если победил первый бот
     */
    private boolean playGame(BotType firstBot,
                             BotType secondBot,
                             long seed) {

        List<Player> players = List.of(
                new Player("Игрок 1", List.of()),
                new Player("Игрок 2", List.of())
        );

        GameInitializer initializer = new GameInitializer(
                new Random(seed)
        );

        GameState state = initializer.initialize(players);

        List<BotStrategy> bots = List.of(
                BotFactory.createBot(firstBot, state),
                BotFactory.createBot(secondBot, state)
        );

        GameRunner runner = new GameRunner(state, bots);

        Player loser = runner.playGame();

        return loser == state.getPlayers().get(1);
    }

    /**
     * Проводит последовательный турнир между двумя ботами
     *
     * @param firstBot тип первого бота
     * @param secondBot тип второго бота
     * @param gamesCount количество партий
     * @param seed начальное значение генератора случайных чисел
     * @return результаты турнира
     */
    public TournamentResult runSequential(BotType firstBot,
                                          BotType secondBot,
                                          int gamesCount,
                                          long seed) {

        if (firstBot == null || secondBot == null) {
            throw new IllegalArgumentException("Типы ботов не могут быть null");
        }

        if (gamesCount <= 0 || gamesCount % 2 != 0) {
            throw new IllegalArgumentException("Количество партий должно быть положительным и четным");
        }

        Random random = new Random(seed);

        int firstWins = 0;
        int secondWins = 0;

        for (int i = 0; i < gamesCount; i += 2) {

            long gameSeed = random.nextLong();

            if (playGame(firstBot, secondBot, gameSeed)) {
                firstWins++;
            } else {
                secondWins++;
            }

            if (playGame(secondBot, firstBot, gameSeed)) {
                secondWins++;
            } else {
                firstWins++;
            }
        }

        return new TournamentResult(firstBot, secondBot, firstWins, secondWins);
    }

    /**
     * Проводит турнир между двумя ботами в несколько потоков
     *
     * @param firstBot тип первого бота
     * @param secondBot тип второго бота
     * @param gamesCount количество партий
     * @param seed начальное значение генератора случайных чисел
     * @param threadCount количество потоков
     * @return результаты турнира
     */
    public TournamentResult runParallel(BotType firstBot,
                                        BotType secondBot,
                                        int gamesCount,
                                        long seed,
                                        int threadCount) {

        if (firstBot == null || secondBot == null) {
            throw new IllegalArgumentException("Типы ботов не могут быть null");
        }

        if (gamesCount <= 0 || gamesCount % 2 != 0) {
            throw new IllegalArgumentException("Количество партий должно быть положительным и четным");
        }

        if (threadCount <= 0) {
            throw new IllegalArgumentException("Количество потоков должно быть положительным");
        }

        Random random = new Random(seed);

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        List<Future<Integer>> results = new ArrayList<>();

        int firstWins = 0;

        try {
            for (int i = 0; i < gamesCount; i += 2) {

                long gameSeed = random.nextLong();

                Future<Integer> result = executor.submit(() -> {

                    int wins = 0;

                    if (playGame(firstBot, secondBot, gameSeed)) {
                        wins++;
                    }

                    if (!playGame(secondBot, firstBot, gameSeed)) {
                        wins++;
                    }

                    return wins;
                });

                results.add(result);
            }

            for (Future<Integer> result : results) {
                firstWins += result.get();
            }

            return new TournamentResult(
                    firstBot,
                    secondBot,
                    firstWins,
                    gamesCount - firstWins
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Турнир был прерван", e);

        } catch (ExecutionException e) {
            throw new IllegalStateException("Ошибка при выполнении партии", e.getCause());

        } finally {
            executor.shutdownNow();
        }
    }
}