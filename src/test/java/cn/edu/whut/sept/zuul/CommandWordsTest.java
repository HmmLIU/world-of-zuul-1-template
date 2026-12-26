package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 验证命令词表的识别、帮助文本生成以及枚举声明顺序。
 */
class CommandWordsTest
{
    private final CommandWords words = new CommandWords();

    @Test
    void recognizesEveryDeclaredCommandWord()
    {
        for (CommandWord command : CommandWord.values()) {
            if (!command.isUnknown()) {
                assertTrue(words.isCommand(command.getWord()));
                assertSame(command, words.getCommandWord(command.getWord()));
            }
        }
    }

    @Test
    void unknownAndMissingWordsMapToUnknown()
    {
        assertSame(CommandWord.UNKNOWN, words.getCommandWord("dance"));
        assertSame(CommandWord.UNKNOWN, words.getCommandWord(""));
        assertSame(CommandWord.UNKNOWN, words.getCommandWord(null));
        assertFalse(words.isCommand("dance"));
        assertFalse(words.isCommand(null));
        assertFalse(words.isCommand(CommandWord.UNKNOWN.getWord()));
    }

    @Test
    void helpTextIsGeneratedFromEveryExecutableCommandInDeclarationOrder()
    {
        String help = words.getCommandList();

        long executableCommands = 0;
        for (CommandWord command : CommandWord.values()) {
            if (!command.isUnknown()) {
                executableCommands++;
            }
        }
        assertEquals(executableCommands, help.lines().count());
        int previous = -1;
        for (CommandWord command : CommandWord.values()) {
            if (!command.isUnknown()) {
                int position = help.indexOf(command.getHelpText());
                assertTrue(position > previous, "missing or out-of-order help for " + command);
                previous = position;
            }
        }
        assertFalse(help.contains("UNKNOWN"));
    }
}
