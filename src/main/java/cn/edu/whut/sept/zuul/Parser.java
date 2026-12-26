package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 从控制台读取用户输入，并将其解析为 {@link Command} 对象。
 *
 * <p>解析器每次读取一行输入，只保留前两个以空白分隔的单词：第一个单词作为命令词，
 * 第二个单词作为可选参数，其后的内容被忽略。</p>
 */
public class Parser
{
    private CommandWords commands;
    private Scanner reader;

    /**
     * 创建解析器，使用标准输入和默认的命令词管理器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 输出输入提示，读取一行用户输入并解析为命令。
     *
     * @return 解析得到的命令；首词不在合法命令表中时返回未知命令
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 输出当前支持的全部命令词。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
