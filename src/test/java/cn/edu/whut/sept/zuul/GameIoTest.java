package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/**
 * 验证游戏可以通过构造器注入输入输出，而不必修改全局标准流。
 */
class GameIoTest
{
    @Test
    void gameCanBeDrivenWithInjectedInputAndOutput()
    {
        Scanner input = new Scanner("go east\nquit\n");
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(captured, true, StandardCharsets.UTF_8);

        new Game(input, output, new FixedRandom(0)).play();
        output.flush();

        String text = captured.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Welcome to the World of Zuul!"));
        assertTrue(text.contains("in a lecture theater"));
        assertTrue(text.contains("Thank you for playing.  Good bye."));
    }

    @Test
    void gameEndsGracefullyWhenScriptedInputRunsOut()
    {
        Scanner input = new Scanner("go east\n");
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(captured, true, StandardCharsets.UTF_8);

        new Game(input, output, new FixedRandom(0)).play();
        output.flush();

        String text = captured.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("in a lecture theater"));
        assertTrue(text.contains("Thank you for playing.  Good bye."));
    }
}
