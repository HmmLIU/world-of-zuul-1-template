package cn.edu.whut.sept.zuul;

/**
 * 表示一条由解析器识别后生成的用户命令。
 *
 * <p>命令由命令词和可选的第二个单词组成。例如输入 {@code go east} 时，命令词为 {@code go}，
 * 第二个单词为 {@code east}。命令词为 {@code null} 表示输入的命令词不在合法命令表中。</p>
 */
public class Command
{
    private String commandWord;
    private String secondWord;

    /**
     * 创建一条命令。
     *
     * @param firstWord 命令词；输入的命令词无法识别时为 {@code null}
     * @param secondWord 第二个单词；输入中没有第二个单词时为 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回命令词。
     *
     * @return 命令词；未知命令返回 {@code null}
     */
    public String getCommandWord()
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
     * @return 命令词为 {@code null} 时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否带有第二个单词。
     *
     * @return 第二个单词不为 {@code null} 时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
