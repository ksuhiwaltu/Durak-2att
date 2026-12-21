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
}