package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/**
 * 验证房间物品展示和 look 命令的端到端行为。
 */
class GameItemTest
{
    @Test
    void welcomeShowsTheStartingRoomsItemWithDescriptionAndWeight()
    {
        String output = play("quit\n");

        assertTrue(output.contains("Items here:"));
        assertTrue(output.contains("map - a folded campus map (1 kg)"));
    }

    @Test
    void lookPrintsTheCurrentRoomAgainWithoutChangingState()
    {
        String output = play("look\nquit\n");

        assertEquals(2, occurrences(output, "You are outside the main entrance of the university."));
        assertEquals(2, occurrences(output, "map - a folded campus map (1 kg)"));
    }

    @Test
    void enteringAnotherRoomShowsThatRoomsItems()
    {
        String output = play("go east\nquit\n");

        assertTrue(output.contains("You are in a lecture theater."));
        assertTrue(output.contains("script - a dog-eared rehearsal script (2 kg)"));
        assertTrue(output.contains("Exits: west"));
    }

    @Test
    void helpIncludesLookCommand()
    {
        String output = play("help\nquit\n");

        assertTrue(output.contains(CommandWord.LOOK.getHelpText()));
    }

    private String play(String script)
    {
        Scanner input = new Scanner(script);
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(captured, true, StandardCharsets.UTF_8);
        new Game(input, output, new FixedRandom(0)).play();
        output.flush();
        return captured.toString(StandardCharsets.UTF_8);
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
}
