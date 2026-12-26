package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 基线特征测试：固定重构前游戏的控制台行为。
 *
 * <p>这些测试只依赖玩家可见的输出，不依赖内部实现。后续重构命令分派和输入输出时，
 * 它们应当在不修改断言的情况下继续通过，从而证明原有玩法没有被破坏。</p>
 */
class GameCharacterizationTest
{
    private InputStream originalIn;
    private PrintStream originalOut;

    @BeforeEach
    void rememberStandardStreams()
    {
        originalIn = System.in;
        originalOut = System.out;
    }

    @AfterEach
    void restoreStandardStreams()
    {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    @Test
    void welcomeShowsStartingRoomAndItsExits()
    {
        String output = play("quit\n");

        assertTrue(output.contains("Welcome to the World of Zuul!"));
        assertTrue(output.contains("You are outside the main entrance of the university."));
        assertTrue(output.contains("Exits:"));
        assertTrue(exitList(output).contains("east"));
        assertTrue(exitList(output).contains("south"));
        assertTrue(exitList(output).contains("west"));
        assertTrue(output.contains("Thank you for playing.  Good bye."));
    }

    @Test
    void goMovesToTheRoomReachedByTheRequestedExit()
    {
        String output = play("go east\nquit\n");

        int startingRoom = output.indexOf("outside the main entrance of the university");
        int lectureTheater = output.indexOf("in a lecture theater");
        assertTrue(startingRoom >= 0);
        assertTrue(lectureTheater > startingRoom);
        assertTrue(output.contains("Exits: west"));
    }

    @Test
    void goWithoutDirectionReportsGoWhere()
    {
        String output = play("go\nquit\n");

        assertTrue(output.contains("Go where?"));
    }

    @Test
    void goThroughMissingExitReportsNoDoor()
    {
        String output = play("go north\nquit\n");

        assertTrue(output.contains("There is no door!"));
        assertEquals(1, occurrences(output, "You are outside the main entrance of the university."));
    }

    @Test
    void unknownCommandIsReportedWithoutEndingTheGame()
    {
        String output = play("dance\nquit\n");

        assertTrue(output.contains("I don't know what you mean..."));
        assertTrue(output.contains("Thank you for playing.  Good bye."));
    }

    @Test
    void helpListsTheBaselineCommandWords()
    {
        String output = play("help\nquit\n");

        assertTrue(output.contains("Your command words are:"));
        String help = helpSection(output);
        assertTrue(help.contains("go"));
        assertTrue(help.contains("help"));
        assertTrue(help.contains("quit"));
    }

    @Test
    void quitWithAnArgumentRefusesToExit()
    {
        String output = play("quit now\nhelp\nquit\n");

        assertTrue(output.contains("Quit what?"));
        assertTrue(output.contains("Your command words are:"));
        assertEquals(1, occurrences(output, "Thank you for playing.  Good bye."));
    }

    @Test
    void invalidMovementDoesNotChangeTheCurrentRoom()
    {
        String output = play("go east\ngo east\ngo west\nquit\n");

        int firstLectureTheater = output.indexOf("in a lecture theater");
        int secondLectureTheater = output.indexOf("in a lecture theater", firstLectureTheater + 1);
        assertTrue(firstLectureTheater >= 0);
        assertEquals(-1, secondLectureTheater, "theater has no east exit, so no second arrival is expected");
        assertTrue(output.indexOf("There is no door!") > firstLectureTheater);
        assertTrue(output.lastIndexOf("outside the main entrance of the university")
                > output.indexOf("There is no door!"));
    }

    private String play(String script)
    {
        System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream capturedOut = new PrintStream(captured, true, StandardCharsets.UTF_8);
        System.setOut(capturedOut);

        new Game().play();
        capturedOut.flush();
        return captured.toString(StandardCharsets.UTF_8);
    }

    private String exitList(String output)
    {
        int start = output.indexOf("Exits:");
        assertTrue(start >= 0);
        int end = output.indexOf('\n', start);
        return end < 0 ? output.substring(start) : output.substring(start, end);
    }

    private String helpSection(String output)
    {
        int start = output.indexOf("Your command words are:");
        int end = output.indexOf('>', start);
        return output.substring(start, end);
    }

    private int occurrences(String text, String part)
    {
        int count = 0;
        int from = 0;
        while (text.indexOf(part, from) >= 0) {
            count++;
            from = text.indexOf(part, from) + part.length();
        }
        return count;
    }
}
