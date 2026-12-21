package console;

import bots.BotStrategy;
import mechanics.GameEvent;
import mechanics.GameInitializer;
import model.GameState;
import model.Player;
import simulation.GameRunner;
import storage.*;
import tournament.BotFactory;
import tournament.BotType;
import tournament.Tournament;
import tournament.TournamentResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Запускает консольное приложение для проведения
 * игровых партий и турниров между ботами
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final GameStateStorage storage =
            new GameStateStorage();

    private static final Path SAVE_PATH = Path.of("save.json");

    private static final Path JOURNAL_PATH = Path.of("journal.json");

    private static final long SEED = 42;

    /**
     * Запускает главное меню приложения
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {

        while (true) {

            System.out.println("\nПЕРЕВОДНОЙ ДУРАК");
            System.out.println("1. Новая игра");
            System.out.println("2. Загрузить игру");
            System.out.println("3. Воспроизвести журнал");
            System.out.println("4. Последовательный турнир");
            System.out.println("5. Параллельный турнир");
            System.out.println("6. Сравнить турниры");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            if (!scanner.hasNextLine()) {
                return;
            }

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> startNewGame();
                    case "2" -> loadGame();
                    case "3" -> replayJournal();
                    case "4" -> runTournament(false);
                    case "5" -> runTournament(true);
                    case "6" -> compareTournaments();

                    case "0" -> {
                        System.out.println("Завершение программы");
                        return;
                    }

                    default -> System.out.println("Неверный пункт меню");
                }

            } catch (IOException e) {
                System.out.println("Ошибка работы с файлом: "
                        + e.getMessage());

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    /**
     * Создает новую игровую партию
     */
    private static void startNewGame() throws IOException {

        List<Player> players = List.of(
                new Player("Игрок 1", List.of()),
                new Player("Игрок 2", List.of())
        );

        GameInitializer initializer = new GameInitializer(new Random(SEED));

        GameState state = initializer.initialize(players);

        playGame(state);
    }

    /**
     * Загружает ранее сохраненную игру
     */
    private static void loadGame() throws IOException {

        GameState state = storage.load(SAVE_PATH);

        System.out.println("Игра успешно загружена");

        playGame(state);
    }

    /**
     * Проводит игровую партию с возможностью сохранения
     *
     * @param state текущее состояние игры
     */
    private static void playGame(GameState state) throws IOException {

        if (!state.getAttacks().isEmpty()) {
            throw new IllegalStateException("Автоматическое продолжение доступно между раундами");
        }

        GameSnapshot initialState = GameSnapshot.fromState(state);

        List<BotStrategy> bots = List.of(
                BotFactory.createBot(BotType.CLASSIC, state),
                BotFactory.createBot(BotType.SMART_TRANSFER, state)
        );

        GameRunner runner = new GameRunner(state, bots);
        GameLogPrinter printer = new GameLogPrinter();

        int printedEvents = 0;
        boolean automatic = false;

        System.out.println("Игрок 1: CLASSIC");
        System.out.println("Игрок 2: SMART_TRANSFER");

        while (!runner.getGame().isGameOver()) {

            if (!automatic) {
                System.out.println("\n1. Следующий раунд");
                System.out.println("2. Сохранить игру");
                System.out.println("3. Сохранить журнал");
                System.out.println("4. Доиграть автоматически");
                System.out.println("0. Вернуться в меню");
                System.out.print("Выберите действие: ");

                if (!scanner.hasNextLine()) {
                    return;
                }

                String choice = scanner.nextLine().trim();

                switch (choice) {

                    case "1" -> {
                        // Проведение следующего раунда
                    }

                    case "2" -> {
                        storage.save(state, SAVE_PATH);
                        System.out.println("Игра сохранена");
                        continue;
                    }

                    case "3" -> {
                        saveJournal(initialState, runner, state);
                        continue;
                    }

                    case "4" -> automatic = true;

                    case "0" -> {
                        return;
                    }

                    default -> {
                        System.out.println("Неверный пункт меню");
                        continue;
                    }
                }
            }

            runner.playRound();

            List<GameEvent> events = runner.getGame().getEvents();

            printer.printEvents(events.subList(printedEvents, events.size()));

            printedEvents = events.size();
        }

        System.out.println("\nИгра завершена");
        System.out.println("Проигравший: " + runner.getGame().getLoser().getName());

        saveJournal(initialState, runner, state);
    }

    /**
     * Сохраняет журнал игровых событий
     *
     * @param initialState начальное состояние
     * @param runner объект проведения партии
     * @param state текущее состояние
     */
    private static void saveJournal(GameSnapshot initialState,
                                    GameRunner runner,
                                    GameState state) throws IOException {

        GameJournal journal = GameJournal.fromGame(
                initialState,
                runner.getGame(),
                state.getPlayers()
        );

        storage.saveJournal(journal, JOURNAL_PATH);

        System.out.println("Журнал сохранен");
    }

    /**
     * Воспроизводит партию из сохраненного журнала
     */
    private static void replayJournal() throws IOException {

        GameJournal journal = storage.loadJournal(JOURNAL_PATH);

        GameReplayer replayer = new GameReplayer();

        GameState restoredState = replayer.replay(journal);

        System.out.println("\nВоспроизведение партии");

        for (GameEventSnapshot event : journal.events()) {
            System.out.println(
                    "Событие: " + event.type()
                            + ", игрок: "
                            + (event.playerIndex() == null
                            ? "-"
                            : restoredState.getPlayers()
                            .get(event.playerIndex()).getName())
                            + ", карта: "
                            + (event.card() == null ? "-" : event.card())
            );
        }

        System.out.println("\nВоспроизведение завершено");

        for (Player player : restoredState.getPlayers()) {
            System.out.println(player.getName()
                    + ": " + player.getHand().size() + " карт");
        }

        System.out.println("Осталось карт в колоде: "
                + restoredState.getDeck().size());
    }

    /**
     * Запускает турнир между выбранными стратегиями
     *
     * @param parallel признак параллельного запуска
     */
    private static void runTournament(boolean parallel) {

        Tournament tournament = new Tournament();

        BotType firstBot = chooseBot();
        BotType secondBot = chooseBot();

        int gamesCount = readGamesCount();

        TournamentResult result;

        if (parallel) {
            result = tournament.runParallel(
                    firstBot, secondBot, gamesCount, SEED, 4
            );
        } else {
            result = tournament.runSequential(
                    firstBot, secondBot, gamesCount, SEED
            );
        }

        printResult(result);
    }

    /**
     * Позволяет выбрать стратегию бота
     *
     * @return выбранный тип бота
     */
    private static BotType chooseBot() {

        System.out.println("\nВыберите стратегию бота:");
        System.out.println("1. CLASSIC");
        System.out.println("2. TRANSFER");
        System.out.println("3. SMART_TRANSFER");

        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Ввод завершен");
        }

        return switch (scanner.nextLine().trim()) {
            case "1" -> BotType.CLASSIC;
            case "2" -> BotType.TRANSFER;
            case "3" -> BotType.SMART_TRANSFER;

            default -> throw new IllegalArgumentException(
                    "Неизвестный тип бота"
            );
        };
    }

    /**
     * Считывает количество партий
     *
     * @return количество партий
     */
    private static int readGamesCount() {

        System.out.print("Введите четное количество партий: ");

        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Ввод завершен");
        }

        return Integer.parseInt(scanner.nextLine().trim());
    }

    /**
     * Выводит статистику турнира
     *
     * @param result результаты турнира
     */
    private static void printResult(TournamentResult result) {

        System.out.println("\nРезультаты турнира");

        System.out.println("Количество партий: "
                + result.totalGames());

        System.out.printf(
                "%s: %d побед (%.2f%%)%n",
                result.firstBot(),
                result.firstWins(),
                result.firstWinPercentage()
        );

        System.out.printf(
                "%s: %d побед (%.2f%%)%n",
                result.secondBot(),
                result.secondWins(),
                result.secondWinPercentage()
        );
    }

    /**
     * Сравнивает результаты последовательного
     * и параллельного проведения турнира
     */
    private static void compareTournaments() {

        Tournament tournament = new Tournament();

        BotType firstBot = chooseBot();
        BotType secondBot = chooseBot();

        int gamesCount = readGamesCount();

        long startSequential = System.nanoTime();

        TournamentResult sequential = tournament.runSequential(
                firstBot, secondBot, gamesCount, SEED
        );

        long sequentialTime = System.nanoTime() - startSequential;

        long startParallel = System.nanoTime();

        TournamentResult parallel = tournament.runParallel(
                firstBot, secondBot, gamesCount, SEED, 4
        );

        long parallelTime = System.nanoTime() - startParallel;

        System.out.println("\nПоследовательный турнир:");
        printResult(sequential);

        System.out.printf(
                "Время выполнения: %.2f мс%n",
                sequentialTime / 1_000_000.0
        );

        System.out.println("\nПараллельный турнир:");
        printResult(parallel);

        System.out.printf(
                "Время выполнения: %.2f мс%n",
                parallelTime / 1_000_000.0
        );

        System.out.println("\nРезультаты совпадают: "
                + sequential.equals(parallel));
    }
}