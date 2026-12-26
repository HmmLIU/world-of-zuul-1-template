package cn.edu.whut.sept.zuul;

/**
 * 游戏支持的顶层命令词。
 *
 * <p>每个可执行命令词同时保存控制台关键字和帮助文本，帮助信息由本枚举统一生成。
 * {@link #UNKNOWN} 表示无法识别的输入，不能注册命令处理器，也不出现在帮助列表中。</p>
 */
public enum CommandWord
{
    /** 沿出口移动到相邻房间。 */
    GO("go", "go DIRECTION - move through an exit to an adjacent room"),

    /** 查看当前房间及其中的物品。 */
    LOOK("look", "look - describe the current room and list its items"),

    /** 拾取当前房间中的一件物品。 */
    TAKE("take", "take ITEM - pick up an item from the current room"),

    /** 放下背包中的一件物品或全部物品。 */
    DROP("drop", "drop ITEM / drop all - put down a carried item or everything"),

    /** 查看房间和背包中的物品及重量。 */
    ITEMS("items", "items - list room items and carried items with total weights"),

    /** 吃掉魔法饼干以增加负重上限。 */
    EAT("eat", "eat cookie - eat a magic cookie to increase carrying capacity"),

    /** 返回上一个到过的房间。 */
    BACK("back", "back - return to the previous room"),

    /** 显示帮助信息。 */
    HELP("help", "help - show this help text"),

    /** 结束游戏。 */
    QUIT("quit", "quit - end the game"),

    /** 无法识别的命令词。 */
    UNKNOWN("", "");

    private final String word;
    private final String helpText;

    /**
     * 创建命令词常量。
     *
     * @param word 用户在控制台输入的关键字
     * @param helpText 帮助列表中对应的一行说明
     */
    CommandWord(String word, String helpText)
    {
        this.word = word;
        this.helpText = helpText;
    }

    /**
     * 返回用户在控制台输入的命令关键字。
     *
     * @return 命令词；{@link #UNKNOWN} 返回空字符串
     */
    public String getWord()
    {
        return word;
    }

    /**
     * 返回帮助信息中显示的命令用法和说明。
     *
     * @return 单行帮助文本；{@link #UNKNOWN} 返回空字符串
     */
    public String getHelpText()
    {
        return helpText;
    }

    /**
     * 判断当前常量是否表示无法识别的命令。
     *
     * @return 仅当当前常量是 {@link #UNKNOWN} 时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return this == UNKNOWN;
    }
}
