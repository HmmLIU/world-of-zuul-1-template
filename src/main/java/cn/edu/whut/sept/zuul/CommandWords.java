package cn.edu.whut.sept.zuul;

/**
 * 管理游戏中合法的命令词。
 *
 * <p>解析器通过本类判断单词是否为命令词，帮助命令通过本类输出完整的合法命令列表。</p>
 */
public class CommandWords
{
    /** 所有合法命令词，顺序决定帮助信息中的显示顺序。 */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建命令词管理器。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定字符串是否为合法命令词。
     *
     * @param aString 待检查的单词，允许为 {@code null}
     * @return 与某个合法命令词完全相同时返回 {@code true}
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 将全部合法命令词输出到标准输出，以空格分隔。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
