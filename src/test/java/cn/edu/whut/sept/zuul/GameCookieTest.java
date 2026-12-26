package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/**
 * 端到端验证魔法饼干的随机摆放、拾取、食用和负重上限增长。
 */
class GameCookieTest
{
    @Test
    void cookieIsPlacedInExactlyOneNonStartingRoom()
    {
        for (int choice = 0; choice < 4; choice++) {
            ByteArrayOutputStream captured = new ByteArrayOutputStream();
            Game game = new Game(new Scanner(""),
                    new PrintStream(captured, true, StandardCharsets.UTF_8), new FixedRandom(choice));
            List<Room> rooms = game.getRooms();

            assertNull(rooms.get(0).findItem("cookie"), "the starting room never contains the cookie");
            int roomsWithCookie = 0;
            for (int index = 1; index < rooms.size(); index++) {
                if (rooms.get(index).findItem("cookie") instanceof MagicCookie) {
                    roomsWithCookie++;
                    assertEquals(1 + choice, index);
                }
            }
            assertEquals(1, roomsWithCookie);
        }
    }

    @Test
    void roomDescriptionRevealsTheCookieInItsRandomRoom()
    {
        String output = play("go east\nquit\n", new FixedRandom(0));

        assertTrue(output.contains("You are in a lecture theater."));
        assertTrue(output.contains("cookie - a magic cookie that smells of cinnamon (1 kg)"));
    }

    @Test
    void eatingCookieRaisesCapacityAndAllowsHeavierLoad()
    {
        String output = play("go south\ntake cookie\neat cookie\ntake monitor\ntake cable\nitems\nquit\n",
                new FixedRandom(2));

        assertTrue(output.contains("You take the cookie (1 kg)."));
        assertTrue(output.contains("You eat the magic cookie. Your carrying capacity increases by 5 kg to 13 kg."));
        assertTrue(output.contains("You take the monitor (6 kg)."));
        assertTrue(output.contains("You take the cable (2 kg)."));
        assertTrue(output.contains("Carried weight: 8 kg (capacity: 13 kg)"));
        assertTrue(output.contains("Room items total weight: 0 kg"));
    }

    @Test
    void eatReportsMissingArgumentAndUnavailableItems()
    {
        String output = play("eat\neat cookie\neat dragon\nquit\n", new FixedRandom(0));

        assertTrue(output.contains("Eat what?"));
        assertTrue(output.contains("You are not carrying the cookie."));
        assertTrue(output.contains("You are not carrying the dragon."));
    }

    @Test
    void ordinaryCarriedItemCannotBeEaten()
    {
        String output = play("go east\ntake script\neat script\nitems\nquit\n", new FixedRandom(0));

        assertTrue(output.contains("You take the script (2 kg)."));
        assertTrue(output.contains("You cannot eat the script."));
        assertTrue(output.contains("Carried weight: 2 kg (capacity: 8 kg)"));
    }

    @Test
    void helpIncludesEatCommand()
    {
        String output = play("help\nquit\n", new FixedRandom(0));

        assertTrue(output.contains(CommandWord.EAT.getHelpText()));
    }

    private String play(String script, Random random)
    {
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(captured, true, StandardCharsets.UTF_8);
        new Game(new Scanner(script), output, random).play();
        output.flush();
        return captured.toString(StandardCharsets.UTF_8);
    }
}
