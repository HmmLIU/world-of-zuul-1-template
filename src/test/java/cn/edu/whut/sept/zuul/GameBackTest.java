package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/**
 * 端到端验证 back 命令的栈式回退规则和边界情况。
 */
class GameBackTest
{
    private static final String OUTSIDE = "outside the main entrance of the university";
    private static final String LAB = "in a computing lab";
    private static final String OFFICE = "in the computing admin office";
    private static final String THEATER = "in a lecture theater";
    private static final String PUB = "in the campus pub";

    @Test
    void backAtStartReportsThatThereIsNoHistory()
    {
        Result result = play("back\nquit\n");

        assertEquals(OUTSIDE, result.room());
        assertTrue(result.output().contains("There is no way back."));
    }

    @Test
    void backReturnsToThePreviousRoomAndPrintsItsDescription()
    {
        Result result = play("go east\nback\nquit\n");

        assertEquals(OUTSIDE, result.room());
        assertEquals(2, occurrences(result.output(), "You are " + OUTSIDE + "."));
        assertTrue(result.output().indexOf("You are " + THEATER + ".") > result.output().indexOf("You are " + OUTSIDE + "."));
    }

    @Test
    void repeatedBackWalksHistoryBackToTheStart()
    {
        Result result = play("go south\ngo east\ngo west\nback\nback\nback\nback\nquit\n");

        assertEquals(OUTSIDE, result.room());
        assertTrue(result.output().contains("You are " + OFFICE + "."));
        assertTrue(result.output().contains("You are " + LAB + "."));
        assertEquals(1, occurrences(result.output(), "There is no way back."));
    }

    @Test
    void failedMovementIsNotRecordedInHistory()
    {
        Result result = play("go north\nback\nquit\n");

        assertEquals(OUTSIDE, result.room());
        assertTrue(result.output().contains("There is no door!"));
        assertTrue(result.output().contains("There is no way back."));
    }

    @Test
    void rejectedBackWithArgumentDoesNotConsumeHistory()
    {
        Result result = play("go east\nback now\nback\nquit\n");

        assertEquals(OUTSIDE, result.room());
        assertTrue(result.output().contains("Back where?"));
        assertEquals(2, occurrences(result.output(), "You are " + OUTSIDE + "."));
    }

    @Test
    void movingAgainAfterBackBuildsNewHistory()
    {
        Result result = play("go east\nback\ngo west\nback\nquit\n");

        assertEquals(OUTSIDE, result.room());
        assertEquals(3, occurrences(result.output(), "You are " + OUTSIDE + "."));
        assertTrue(result.output().contains("You are " + PUB + "."));
    }

    @Test
    void helpIncludesBackCommand()
    {
        Result result = play("help\nquit\n");

        assertTrue(result.output().contains(CommandWord.BACK.getHelpText()));
    }

    private Result play(String script)
    {
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(captured, true, StandardCharsets.UTF_8);
        Game game = new Game(new Scanner(script), output, new FixedRandom(0));
        game.play();
        output.flush();
        return new Result(captured.toString(StandardCharsets.UTF_8),
                game.getPlayer().getCurrentRoom().getShortDescription());
    }

    private int occurrences(String text, String part)
    {
        int count = 0;
        int from = 0;
        while ((from = text.indexOf(part, from)) >= 0) {
            count++;
            from += part.length();
        }
        return count;
    }

    private record Result(String output, String room)
    {
    }
}
