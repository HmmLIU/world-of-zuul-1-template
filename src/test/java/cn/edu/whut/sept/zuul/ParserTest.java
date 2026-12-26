package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/**
 * 验证解析器对注入输入源的处理，包括切词、命令词转换和输入提示。
 */
class ParserTest
{
    private final ByteArrayOutputStream captured = new ByteArrayOutputStream();
    private final PrintStream output = new PrintStream(captured, true, StandardCharsets.UTF_8);

    @Test
    void parsesCommandWordAndSecondWord()
    {
        Command command = parserFor("go east\n").getCommand();

        assertSame(CommandWord.GO, command.getCommandWord());
        assertFalse(command.isUnknown());
        assertTrue(command.hasSecondWord());
        assertEquals("east", command.getSecondWord());
        assertEquals("> ", captured.toString(StandardCharsets.UTF_8));
    }

    @Test
    void keepsOnlyTheFirstTwoWords()
    {
        Command command = parserFor("go east now please\n").getCommand();

        assertSame(CommandWord.GO, command.getCommandWord());
        assertEquals("east", command.getSecondWord());
    }

    @Test
    void commandWithoutArgumentsHasNoSecondWord()
    {
        Command command = parserFor("help\n").getCommand();

        assertSame(CommandWord.HELP, command.getCommandWord());
        assertFalse(command.hasSecondWord());
        assertNull(command.getSecondWord());
    }

    @Test
    void unknownFirstWordProducesUnknownCommand()
    {
        Command command = parserFor("jump north\n").getCommand();

        assertSame(CommandWord.UNKNOWN, command.getCommandWord());
        assertTrue(command.isUnknown());
        assertEquals("north", command.getSecondWord());
    }

    @Test
    void blankLineProducesUnknownCommandWithoutSecondWord()
    {
        Command command = parserFor("\n").getCommand();

        assertTrue(command.isUnknown());
        assertFalse(command.hasSecondWord());
    }

    @Test
    void commandWordsAreLowerCase()
    {
        Command command = parserFor("GO east\n").getCommand();

        assertTrue(command.isUnknown(), "the baseline vocabulary is case-sensitive");
    }

    @Test
    void getCommandListDelegatesToTheCommandVocabulary()
    {
        String help = parserFor("").getCommandList();

        assertTrue(help.contains(CommandWord.GO.getHelpText()));
        assertTrue(help.contains(CommandWord.HELP.getHelpText()));
        assertTrue(help.contains(CommandWord.QUIT.getHelpText()));
    }

    @Test
    void endOfInputProducesQuitSoTheGameCanTerminateGracefully()
    {
        Parser parser = parserFor("");

        Command command = parser.getCommand();

        assertSame(CommandWord.QUIT, command.getCommandWord());
        assertFalse(command.hasSecondWord());
        assertFalse(command.isUnknown());
    }

    private Parser parserFor(String input)
    {
        return new Parser(new Scanner(input), output);
    }
}
