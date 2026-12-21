package tournament;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

public class TournamentTest {

    @Test
    @Timeout(10)
    void tournamentPlaysCorrectNumberOfGames() {
        Tournament tournament = new Tournament();

        TournamentResult result = tournament.runSequential(
                BotType.CLASSIC,
                BotType.SMART_TRANSFER,
                20,
                42
        );

        assertEquals(20, result.totalGames());
        assertEquals(20, result.firstWins() + result.secondWins());
        assertEquals(BotType.CLASSIC, result.firstBot());
        assertEquals(BotType.SMART_TRANSFER, result.secondBot());
    }

    @Test
    @Timeout(10)
    void sameSeedProducesSameTournamentResult() {
        Tournament tournament = new Tournament();

        TournamentResult result1 = tournament.runSequential(
                BotType.CLASSIC,
                BotType.SMART_TRANSFER,
                20,
                42
        );

        TournamentResult result2 = tournament.runSequential(
                BotType.CLASSIC,
                BotType.SMART_TRANSFER,
                20,
                42
        );

        assertEquals(result1, result2);
    }

    @Test
    void correctWinPercentage() {
        TournamentResult result = new TournamentResult(
                BotType.CLASSIC,
                BotType.TRANSFER,
                30,
                70
        );

        assertEquals(100, result.totalGames());
        assertEquals(30.0, result.firstWinPercentage(), 0.001);
        assertEquals(70.0, result.secondWinPercentage(), 0.001);
    }

    @Test
    void oddNumberOfGamesThrowsException() {
        Tournament tournament = new Tournament();

        assertThrows(IllegalArgumentException.class,
                () -> tournament.runSequential(
                        BotType.CLASSIC,
                        BotType.TRANSFER,
                        5,
                        42
                ));
    }

    @Test
    void zeroGamesThrowsException() {
        Tournament tournament = new Tournament();

        assertThrows(IllegalArgumentException.class,
                () -> tournament.runSequential(
                        BotType.CLASSIC,
                        BotType.TRANSFER,
                        0,
                        42
                ));
    }

    @Test
    @Timeout(15)
    void parallelTournamentPlaysCorrectNumberOfGames() {
        Tournament tournament = new Tournament();

        TournamentResult result = tournament.runParallel(
                BotType.CLASSIC,
                BotType.SMART_TRANSFER,
                20,
                42,
                4
        );

        assertEquals(20, result.totalGames());
        assertEquals(20, result.firstWins() + result.secondWins());
    }

    @Test
    @Timeout(30)
    void sequentialAndParallelResultsAreEqual() {
        Tournament tournament = new Tournament();

        TournamentResult sequential = tournament.runSequential(
                BotType.CLASSIC,
                BotType.SMART_TRANSFER,
                100,
                42
        );

        TournamentResult parallel = tournament.runParallel(
                BotType.CLASSIC,
                BotType.SMART_TRANSFER,
                100,
                42,
                4
        );

        assertEquals(sequential, parallel);
    }

    @Test
    @Timeout(30)
    void differentThreadCountsProduceSameResult() {
        Tournament tournament = new Tournament();

        TournamentResult result1 = tournament.runParallel(
                BotType.TRANSFER,
                BotType.SMART_TRANSFER,
                20,
                42,
                2
        );

        TournamentResult result2 = tournament.runParallel(
                BotType.TRANSFER,
                BotType.SMART_TRANSFER,
                20,
                42,
                4
        );

        assertEquals(result1, result2);
    }

    @Test
    void invalidThreadCountThrowsException() {
        Tournament tournament = new Tournament();

        assertThrows(IllegalArgumentException.class,
                () -> tournament.runParallel(
                        BotType.CLASSIC,
                        BotType.SMART_TRANSFER,
                        20,
                        42,
                        0
                ));
    }
}