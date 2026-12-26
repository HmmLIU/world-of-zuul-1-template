package cn.edu.whut.sept.zuul;

import java.util.Objects;

/**
 * 表示一条由解析器识别后生成的用户命令。
 *
 * <p>命令由强类型的 {@link CommandWord} 和可选的第二个单词组成。例如输入 {@code go east} 时，
 * 命令词为 {@link CommandWord#GO}，第二个单词为 {@code east}。使用枚举代替字符串表示命令词，
 * 可以让编译器帮助发现拼写错误，并使命令分派器能够直接按枚举值查找处理器。</p>
 */
public class Command
{
    private final CommandWord commandWord;
    private final String secondWord;

    /**
     * 创建一条命令。
     *
     * @param commandWord 命令词，不能为 {@code null}；无法识别的输入使用 {@link CommandWord#UNKNOWN}
     * @param secondWord 第二个单词；输入中没有第二个单词时为 {@code null}
     * @throws NullPointerException 当 {@code commandWord} 为 {@code null} 时抛出
     */
    public Command(CommandWord commandWord, String secondWord)
    {
        this.commandWord = Objects.requireNonNull(commandWord, "commandWord");
        this.secondWord = secondWord;
    }

    /**
     * 返回强类型的命令词。
     *
     * @return 命令词；未知命令返回 {@link CommandWord#UNKNOWN}
     */
    public CommandWord getCommandWord()
    {
        return commandWord;
    }

    /**
     * 返回命令的第二个单词。
     *
     * @return 第二个单词；不存在时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令词是否未被识别。
     *
     * @return 命令词为 {@link CommandWord#UNKNOWN} 时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return commandWord.isUnknown();
    }

    /**
     * 判断命令是否带有第二个单词。
     *
     * @return 第二个单词不为 {@code null} 时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return secondWord != null;
    }
}
