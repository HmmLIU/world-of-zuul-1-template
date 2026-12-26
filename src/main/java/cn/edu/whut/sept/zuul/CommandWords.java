package cn.edu.whut.sept.zuul;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 管理游戏命令词表，负责“输入字符串 → {@link CommandWord}”的查找以及帮助文本的生成。
 *
 * <p>命令词表完全由 {@link CommandWord} 枚举生成，是命令关键字和帮助文本的唯一数据源。
 * 本类只负责生成文本，不直接打印，因此帮助信息可以输出到任意 {@link java.io.PrintStream}，
 * 也便于在测试中直接断言。</p>
 */
public class CommandWords
{
    private final Map<String, CommandWord> validCommands;

    /**
     * 根据 {@link CommandWord} 枚举构建只读命令词表，并保持枚举的声明顺序。
     */
    public CommandWords()
    {
        Map<String, CommandWord> lookup = new LinkedHashMap<>();
        for (CommandWord command : CommandWord.values()) {
            if (!command.isUnknown()) {
                lookup.put(command.getWord(), command);
            }
        }
        validCommands = Collections.unmodifiableMap(lookup);
    }

    /**
     * 查找控制台单词对应的命令词。
     *
     * @param word 用户输入的首个单词，允许为 {@code null}
     * @return 匹配的命令词；无法匹配时返回 {@link CommandWord#UNKNOWN}
     */
    public CommandWord getCommandWord(String word)
    {
        CommandWord command = validCommands.get(word);
        return command == null ? CommandWord.UNKNOWN : command;
    }

    /**
     * 判断给定字符串是否为合法命令词。
     *
     * @param word 待检查的单词，允许为 {@code null}
     * @return 属于合法命令词时返回 {@code true}
     */
    public boolean isCommand(String word)
    {
        return !getCommandWord(word).isUnknown();
    }

    /**
     * 生成全部命令的帮助文本，每行一条，由枚举中的声明顺序决定显示顺序。
     *
     * @return 所有可执行命令的用法说明；不含 {@link CommandWord#UNKNOWN}
     */
    public String getCommandList()
    {
        StringBuilder list = new StringBuilder();
        for (CommandWord command : validCommands.values()) {
            if (list.length() > 0) {
                list.append(System.lineSeparator());
            }
            list.append(command.getHelpText());
        }
        return list.toString();
    }
}
