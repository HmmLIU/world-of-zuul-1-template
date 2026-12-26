package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.Objects;
import java.util.Scanner;

/**
 * 从指定输入源读取用户输入，并将其解析为 {@link Command} 对象。
 *
 * <p>解析器每次读取一行输入，只保留前两个以空白分隔的单词：第一个单词作为命令词，
 * 第二个单词作为可选参数，其后的内容被忽略。输入源和输入提示的输出目标均由构造器注入，
 * 生产环境使用标准输入输出，测试可以传入内存中的字符串输入和字节流输出。</p>
 */
public class Parser
{
    private final CommandWords commands;
    private final Scanner reader;
    private final PrintStream out;

    /**
     * 创建使用标准输入 {@code System.in} 和标准输出 {@code System.out} 的解析器。
     */
    public Parser()
    {
        this(new Scanner(System.in), System.out);
    }

    /**
     * 使用指定的输入源和输出目标创建解析器。
     *
     * @param reader 读取用户输入行的扫描器
     * @param out 输出输入提示的目标流
     * @throws NullPointerException 当 {@code reader} 或 {@code out} 为 {@code null} 时抛出
     */
    public Parser(Scanner reader, PrintStream out)
    {
        this.commands = new CommandWords();
        this.reader = Objects.requireNonNull(reader, "reader");
        this.out = Objects.requireNonNull(out, "out");
    }

    /**
     * 输出输入提示，读取一行用户输入并解析为命令。
     *
     * @return 解析得到的命令；首词不在合法命令表中时返回未知命令，输入已耗尽时返回 {@code quit} 命令
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        out.print("> ");
        out.flush();

        if (!reader.hasNextLine()) {
            // 非交互输入提前结束时主动结束主循环，避免抛出 NoSuchElementException 或反复读到空输入。
            return new Command(CommandWord.QUIT, null);
        }
        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if (tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if (tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        CommandWord commandWord = commands.getCommandWord(word1);
        return new Command(commandWord, word2);
    }

    /**
     * 返回当前支持的全部命令的用法说明，供帮助命令或其他展示层使用。
     *
     * @return 每行一条命令说明的帮助文本
     */
    public String getCommandList()
    {
        return commands.getCommandList();
    }
}
