package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/**
 * 端到端验证 take、drop、items 命令以及负重限制。
 */
class GameInventoryTest
{
    @Test
    void itemsCommandReportsRoomAndInventoryWeightsAtStart()
    {
        String output = play("items\nquit\n");

        assertTrue(output.contains("Items in this room:"));
        assertTrue(output.contains("map - a folded campus map (1 kg)"));
        assertTrue(output.contains("Room items total weight: 1 kg"));
        assertTrue(output.contains("Items you are carrying:"));
        assertTrue(output.contains("  none"));
        assertTrue(output.contains("Carried weight: 0 kg (capacity: 8 kg)"));
    }

    @Test
    void takeMovesAnItemFromTheRoomIntoTheInventory()
    {
        String output = play("take map\nlook\nitems\nquit\n");

        assertTrue(output.contains("You take the map (1 kg)."));
        assertTrue(output.contains("Carried weight: 1/8 kg."));
        assertTrue(output.contains("Items here: none"));
        assertTrue(output.contains("Room items total weight: 0 kg"));
        assertTrue(output.contains("Carried weight: 1 kg (capacity: 8 kg)"));
        assertEquals(2, occurrences(output, "map - a folded campus map (1 kg)"));
    }

    @Test
    void takeReportsMissingArgumentsAndMissingItems()
    {
        String output = play("take\ntake dragon\nquit\n");

        assertTrue(output.contains("Take what?"));
        assertTrue(output.contains("There is no dragon here."));
    }

    @Test
    void rejectsItemThatWouldExceedCarryingCapacityAndLeavesItInTheRoom()
    {
        String output = play("take map\ngo south\ntake monitor\ntake cable\nitems\nquit\n");

        assertTrue(output.contains("You take the monitor (6 kg)."));
        assertTrue(output.contains("You cannot carry the cable: it is too heavy."));
        assertTrue(output.contains("You are carrying 7 kg of a possible 8 kg."));
        assertFalse(output.contains("You take the cable"));
        assertTrue(output.contains("Room items total weight: 2 kg"));
        assertTrue(output.contains("Carried weight: 7 kg (capacity: 8 kg)"));
    }

    @Test
    void allowsCarryingExactlyTheCapacityLimit()
    {
        String output = play("take map\ngo south\ntake monitor\ngo east\ntake stamp\nitems\nquit\n");

        assertTrue(output.contains("You take the stamp (1 kg)."));
        assertTrue(output.contains("Carried weight: 8/8 kg."));
        assertTrue(output.contains("Room items total weight: 7 kg"));
        assertTrue(output.contains("Carried weight: 8 kg (capacity: 8 kg)"));
    }

    @Test
    void dropMovesAnItemBackAndDropAllEmptiesTheInventory()
    {
        String output = play("take map\ngo west\ntake mug\ndrop map\nitems\ndrop all\nitems\ndrop all\nquit\n");

        assertTrue(output.contains("You drop the map (1 kg)."));
        assertTrue(output.contains("Room items total weight: 1 kg"));
        assertTrue(output.contains("Carried weight: 3 kg (capacity: 8 kg)"));
        assertTrue(output.contains("You drop all your items (3 kg)."));
        assertTrue(output.contains("Room items total weight: 4 kg"));
        assertTrue(output.contains("Carried weight: 0 kg (capacity: 8 kg)"));
        assertTrue(output.contains("You are not carrying anything."));
    }

    @Test
    void dropReportsMissingArgumentsAndItemsThatAreNotCarried()
    {
        String output = play("drop\ndrop map\ndrop sword\nquit\n");

        assertTrue(output.contains("Drop what?"));
        assertTrue(output.contains("You are not carrying the map."));
        assertTrue(output.contains("You are not carrying the sword."));
    }

    @Test
    void helpListsPlayerInventoryCommands()
    {
        String output = play("help\nquit\n");

        assertTrue(output.contains(CommandWord.TAKE.getHelpText()));
        assertTrue(output.contains(CommandWord.DROP.getHelpText()));
        assertTrue(output.contains(CommandWord.ITEMS.getHelpText()));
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
